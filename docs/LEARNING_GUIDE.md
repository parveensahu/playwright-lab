# Playwright (Java + TestNG) + Agentic QA Workflow — Build-It-Yourself Guide

This guide starts from **where `playwright-lab` is today** and grows it, one step at a time, into:

1. A production-style **Playwright + Java + TestNG** UI framework for SauceDemo (`https://www.saucedemo.com`).
2. An **AI agent pipeline**: Jira story → test cases → coverage review → automation → execution → defects → Jira update.
3. A **knowledge base** of the framework built with **graphify**, so agents (and you) can query it.

Every step has the same shape so you can revise as you build:

- **Learn** — the concept, in a few lines.
- **Build** — what *you* write (signatures and hints, not finished code).
- **Checkpoint** — how you know it works.
- **Revise** — questions to answer from memory before moving on.

Do the steps in order. Commit after each checkpoint (`git init` first — the project isn't a git repo yet).

---

## Where you are now (Step 0 — already done)

| File | Concepts you've covered |
|---|---|
| `src/main/java/com/learn/qa/FirstScript.java` | Playwright → Browser → BrowserContext → Page hierarchy, `getByPlaceholder`, `getByRole`, `getByTestId` with `setTestIdAttribute("data-test")`, `first/last/nth`, `filter(hasText)`, chaining, screenshot |
| `src/main/java/com/learn/qa/ActionsLab.java` | Auto-wait / actionability, `fill` vs `pressSequentially`, `press`, `check`, `selectOption`, `hover`, `TimeoutError` |
| `src/main/java/com/learn/qa/AssertionsLab.java` | Web-first assertions (`assertThat(page).hasURL`, `hasCount`, `not().isVisible()`), retrying assertion vs snapshot read, custom assertion timeout |
| `src/test/java/com/learn/qa/LoginTest.java` | TestNG `@BeforeMethod/@AfterMethod(alwaysRun)`, groups, `-Dheadless` system property |

Good foundation. What's missing is *structure*: config, browser lifecycle, page objects, data, reporting, parallel safety, CI. That's Part A.

---

# PART A — The Playwright framework

## Step 1 — Clean up the build (pom.xml)

**Learn.** Maven decides Java version, dependencies, and how tests run (Surefire). Small mistakes here cause confusing failures later.

**Build.** Fix these issues in your current `pom.xml`:

1. Delete `maven.compiler.source` / `maven.compiler.target` = `1.7` (they contradict `maven.compiler.release=17`; text blocks `"""` need Java 15+).
2. Remove the `junit:junit:4.11` dependency — you're on TestNG now.
3. Bump `maven-compiler-plugin` to `3.13.0` and `maven-surefire-plugin` to `3.5.x` (2.22 is old and TestNG support is weaker).
4. Configure Surefire to run a suite file:

```xml
<plugin>
  <artifactId>maven-surefire-plugin</artifactId>
  <version>3.5.2</version>
  <configuration>
    <suiteXmlFiles>
      <suiteXmlFile>${suiteXml}</suiteXmlFile>
    </suiteXmlFiles>
  </configuration>
</plugin>
```
and add `<suiteXml>testng.xml</suiteXml>` to `<properties>` so you can switch suites with `-DsuiteXml=smoke.xml`.

5. Move the three labs out of `src/main` into `src/test/java/com/learn/qa/labs/` (framework code goes in `src/main`; experiments shouldn't ship).

**Checkpoint.** `mvn clean test` runs `LoginTest` and passes.

**Revise.** Why does `maven.compiler.release` beat `source/target`? What does Surefire do? Why is Playwright a compile-scope dependency but TestNG test-scope?

---

## Step 2 — testng.xml and TestNG essentials

**Learn.** TestNG concepts you'll use everywhere: suite/test/class hierarchy, `@BeforeSuite`→`@BeforeClass`→`@BeforeMethod` order, `groups`, `priority`, `dependsOnMethods`, `@DataProvider`, `parallel="methods|classes|tests"` + `thread-count`, listeners, `retryAnalyzer`.

**Build.**
- Create `testng.xml` at the project root with one `<test>` that includes group `smoke` and `regression`.
- Create `smoke.xml` that includes only group `smoke`.
- Add a `@Parameters("browser")` param in the XML (`chromium` for now) — you'll use it in Step 4.

**Checkpoint.** `mvn test -DsuiteXml=smoke.xml` runs only smoke tests.

**Revise.** Difference between `alwaysRun=true` on `@AfterMethod` vs on `@Test`? When would `dependsOnMethods` hurt you in parallel runs?

---

## Step 3 — Configuration

**Learn.** Never hard-code URLs, users, timeouts, or browser names. Precedence rule: **system property (`-D`) > environment variable > properties file > default**.

**Build.**
- `src/main/resources/config.properties`: `baseUrl`, `browser`, `headless`, `defaultTimeoutMs`, `traceOnFailure`.
- `src/main/java/com/learn/qa/config/ConfigReader.java` with `static String get(String key)` implementing the precedence rule above.
- Secrets (passwords, Jira tokens, API keys) never go in this file — only env vars.

**Checkpoint.** `mvn test -Dbrowser=firefox -Dheadless=false` changes behaviour without editing code.

**Revise.** Why load from the classpath instead of a file path?

---

## Step 4 — Browser lifecycle that is safe in parallel

**Learn.** The four Playwright objects have very different costs:

| Object | Cost | Scope in a framework |
|---|---|---|
| `Playwright` | heavy (starts driver process), **not thread-safe** | one per thread |
| `Browser` | heavy | one per thread |
| `BrowserContext` | cheap, fully isolated (cookies, storage) | one per **test** |
| `Page` | cheap | one per test (or more for multi-tab) |

So: `ThreadLocal<Playwright>`, `ThreadLocal<Browser>`, and a fresh context per test.

**Build.**
- `src/main/java/com/learn/qa/core/PlaywrightFactory.java`
  - `ThreadLocal<Playwright> pw; ThreadLocal<Browser> browser; ThreadLocal<BrowserContext> ctx; ThreadLocal<Page> page;`
  - `Page initBrowser(String browserName)` → switch on `chromium | firefox | webkit` (also try `setChannel("chrome")`).
  - set `page.setDefaultTimeout(...)` from config, `setTestIdAttribute("data-test")`.
  - `void tearDown()` closes context → browser → playwright and calls `ThreadLocal.remove()`.
- `src/test/java/com/learn/qa/base/BaseTest.java` — `@BeforeMethod` / `@AfterMethod(alwaysRun = true)` delegating to the factory. Refactor `LoginTest` to extend it.

**Checkpoint.** Add 4 trivial tests, set `parallel="methods" thread-count="4"` — they run simultaneously with no cross-talk.

**Revise.** Why not share one `BrowserContext` across tests? What leaks if you forget `ThreadLocal.remove()`?

---

## Step 5 — Page Object Model

**Learn.** Pages expose *intent* (`login(user, pass)`), not locators. Locators are `Locator` fields created in the constructor (they're lazy — creating them doesn't touch the DOM). Assertions live in **tests**, not pages (keep pages reusable). Methods that navigate return the next page object (fluent flow).

**Build** in `src/main/java/com/learn/qa/pages/`:
- `BasePage` (holds `Page page`, common header/menu, `cartBadge()`)
- `LoginPage` → `InventoryPage login(String user, String pass)`, `String errorText()`
- `InventoryPage` → `addToCart(String productName)` (use `filter(hasText)` like in FirstScript), `sortBy(String option)`, `List<String> productNames()`, `List<Double> prices()`
- `CartPage`, `CheckoutInfoPage`, `CheckoutOverviewPage`, `CheckoutCompletePage`

Locator priority to practise: `getByRole` > `getByLabel/Placeholder` > `getByTestId` > CSS > XPath (last resort).

**Checkpoint.** Write `CheckoutTest.endToEndPurchase()` that reads like a story: login → add 2 items → cart → checkout → "Thank you for your order!".

**Revise.** Why return page objects from actions? What's wrong with `isVisible()` inside an `if` in a test?

---

## Step 6 — Test data and DataProviders

**Learn.** Data-driven testing separates *what* from *how*. SauceDemo gives great negative data: `locked_out_user`, `problem_user`, `performance_glitch_user`, `error_user`, `visual_user`.

**Build.**
- `src/test/resources/testdata/users.json` (add Jackson `com.fasterxml.jackson.core:jackson-databind` to the pom).
- `src/test/java/com/learn/qa/data/LoginData.java` with `@DataProvider(name = "invalidLogins", parallel = true)`.
- `LoginTest.invalidLoginShowsError(String user, String pass, String expectedError)`.

**Checkpoint.** One test method, 5+ rows, each row a separate result in the report.

**Revise.** What does `parallel = true` on a DataProvider do, and why does Step 4 make it safe?

---

## Step 7 — Advanced Playwright you should be able to explain in an interview

Do each as a small test in `src/test/java/com/learn/qa/labs/advanced/`:

| Topic | What to try |
|---|---|
| **Auth reuse (storageState)** | In `@BeforeSuite` log in once, `context.storageState(new StorageStateOptions().setPath(...))`; new contexts load it with `setStorageStatePath`. Measure the time saved. |
| **Network interception** | `page.route("**/*.{png,jpg}", Route::abort)` to block images; `route.fulfill()` to mock a response. |
| **Waiting for network** | `page.waitForResponse(...)` around an action. |
| **API testing** | `playwright.request().newContext()` → `APIRequestContext.get/post` + `assertThat(response).isOK()` (use `https://reqres.in` or similar). |
| **Frames / dialogs / tabs** | `frameLocator`, `page.onDialog(d -> d.accept())`, `context.waitForPage(...)` (use the-internet.herokuapp.com). |
| **File upload/download** | `setInputFiles`, `page.waitForDownload(...)`. |
| **Soft assertions** | TestNG `SoftAssert` + `assertAll()` — and why Playwright's `assertThat` is still preferred for UI state. |
| **Visual check** | `page.screenshot()` + compare — note Playwright Java has no built-in `toHaveScreenshot`; discuss options. |
| **Codegen & Inspector** | `mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="codegen saucedemo.com"`; `PWDEBUG=1` |

**Revise.** When is network mocking the *wrong* choice for an E2E test?

---

## Step 8 — Evidence: tracing, screenshots, video, reports

**Learn.** A failing test is only useful if it explains itself. Playwright's **trace** (DOM snapshots + network + console per step) is the best debugging artifact there is.

**Build.**
- In `PlaywrightFactory`: `context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true))`.
- `src/test/java/com/learn/qa/listeners/TestListener.java implements ITestListener`:
  - `onTestFailure` → screenshot + `tracing().stop(setPath("target/traces/<test>.zip"))`.
  - `onTestSuccess` → stop tracing **without** saving (keep disk small).
- Reporting: add **Allure TestNG** (`io.qameta.allure:allure-testng`) or ExtentReports. Attach the screenshot/trace to the report. Use `@Description`, `@Severity`, and a `@Link`/`@Issue` with the **Jira key** — Part B depends on this.
- Optional: `RetryAnalyzer implements IRetryAnalyzer` (max 1 retry) — and record retried tests as *flaky*, don't hide them.

**Checkpoint.** Break a locator on purpose → report shows screenshot, and `npx playwright show-trace target/traces/x.zip` (or `trace.playwright.dev`) replays the failure.

**Revise.** Why is a retry analyzer dangerous if you don't report flakiness?

---

## Step 9 — Traceability: link every test to a Jira key

**Learn.** The AI pipeline must answer "which tests cover story SCRUM-12, and did they pass?" That only works if each test carries its IDs.

**Build.**
- Custom annotation `@TestCaseId(story = "SCRUM-12", testCase = "TC-SCRUM-12-03")` in `src/main/java/com/learn/qa/annotations/`.
- `TestListener` writes `target/results/results.json`: `[{story, testCase, method, status, durationMs, error, screenshot, trace}]`.

This JSON file is the **contract** between the framework and the agents in Part B. Keep it stable.

**Checkpoint.** After `mvn test`, `results.json` lists every test with its Jira keys.

---

## Step 10 — CI

**Build.** `.github/workflows/ui-tests.yml`: setup Java 17 → `mvn -B -DskipTests install` → `mvn exec:java ... -D exec.args="install --with-deps chromium"` → `mvn test -Dheadless=true` → upload `target/allure-results`, `target/traces`, `results.json` as artifacts.

**Checkpoint.** A push runs the smoke suite green in CI.

At this point Part A is a complete, interview-ready framework.

---

# PART B — Agentic QA workflow

## Step 11 — Agent concepts (read before building)

Learn these terms; every later step uses them:

| Concept | Meaning |
|---|---|
| **LLM call vs workflow vs agent** | One prompt → one answer; *code* decides the steps (workflow); the *model* decides which tool to call next in a loop (agent). Use the simplest that works. |
| **Tool use / function calling** | You describe tools (name, description, JSON schema); the model returns `tool_use` requests; *your code* runs them and sends back `tool_result`. |
| **Agent loop** | `while (stop_reason == tool_use) { run tools; send results; call model again }` |
| **MCP (Model Context Protocol)** | A standard way to expose tools (Jira, Playwright browser, filesystem) to any agent, instead of hand-writing each integration. |
| **Subagents / orchestrator** | One coordinating agent hands focused tasks to specialised agents with their own instructions and context. |
| **Structured output** | Force the model to return JSON matching a schema (e.g. a test case list) so the next step can parse it. |
| **Human-in-the-loop gate** | A deliberate stop where a person approves before anything irreversible (creating Jira issues, merging code). |
| **Grounding / RAG / knowledge base** | Give the agent the *real* facts (page objects, existing tests, app behaviour) instead of letting it guess. That's what graphify provides. |
| **Evals** | A fixed set of inputs + expected outputs to measure whether your agent prompts got better or worse. |

## Step 12 — Architecture of the pipeline

```
           ┌──────────────── Orchestrator (you / Claude Code main session) ─────────────────┐
Jira story │                                                                                │
   │       ▼                                                                                ▼
   ├─> [1 Story Reader] ─> [2 Test Designer] ─> [3 Coverage Reviewer] ─(human approves)─> [4 Automation Engineer]
   │      Jira MCP           test-cases/*.md        review report        ▲                  writes Page/Test code
   │                                                │ gaps → back to 2 ──┘                  using knowledge base
   │                                                                                            │
   │                                                              [5 Executor]  <───────────────┘
   │                                                               mvn test → results.json
   │                                                                     │
   └───────────── Jira updated <── [7 Jira Reporter] <── [6 Defect Logger] (failures → triage → bug)
```

Artifacts live in the repo so every hand-off is reviewable:

```
ai/
  stories/SCRUM-12.json          # 1 output
  testcases/SCRUM-12.md          # 2 output (and 3 revises it)
  reviews/SCRUM-12-review.md     # 3 output: coverage matrix + gaps
  runs/2026-11-28/results.json   # 5 output (copied from target/results)
  defects/SCRUM-12-defects.md    # 6 output (drafts before creating in Jira)
```

**Design rule:** agents 1–3 and 6–7 *read and draft*; only after your approval do they *write* to Jira. Agent 4 writes code you review like a PR.

## Step 13 — Set up Jira (free) and connect it

1. Create a free Jira Cloud site (Atlassian free plan) with a Scrum project, e.g. key `SCRUM`.
2. Write 4–5 user stories for SauceDemo with acceptance criteria in Given/When/Then — e.g. *"As a shopper I can sort products by price"*, *"Locked-out user sees an error"*, *"Checkout requires first name, last name, postal code"*, *"Cart badge reflects item count"*.
3. Decide how test cases and executions are stored:
   - **Simple (no plugin):** test cases as a Jira issue type "Test" or sub-tasks of the story; execution result as a comment + label (`automation-passed` / `automation-failed`); defects as issue type **Bug** linked "is blocked by"/"relates to" the story.
   - **With Xray or Zephyr (if your company uses one):** native Test / Test Execution issues; Xray can import TestNG XML results directly. Learn this later — start simple.
4. Create an API token (Atlassian account → Security → API tokens). Store it only as env vars: `JIRA_BASE_URL`, `JIRA_EMAIL`, `JIRA_API_TOKEN`. Add `.env` to `.gitignore`.
5. Connect Claude Code to Jira using the **Atlassian Remote MCP server** (check Atlassian's docs for the current server URL and `claude mcp add` command; it uses OAuth in the browser). Verify by asking: *"List the stories in project SCRUM."*

**Revise.** Why keep agents read-only by default? What is the blast radius of a leaked Jira token?

## Step 14 — Build ONE agent by hand in Java (to truly understand the loop)

Before using ready-made subagents, write the loop yourself once. Create `src/main/java/com/learn/qa/ai/StoryReaderAgent.java`.

- Dependency: `com.anthropic:anthropic-java:3.3.0`. API key via `ANTHROPIC_API_KEY` env var.
- One tool, `get_jira_issue(issue_key)`, implemented by you with `java.net.http.HttpClient` calling `GET {JIRA_BASE_URL}/rest/api/3/issue/{key}` with Basic auth (`email:token`, base64).
- The loop:

```java
AnthropicClient client = AnthropicOkHttpClient.fromEnv();

Tool getIssue = Tool.builder()
    .name("get_jira_issue")
    .description("Fetch a Jira issue (summary, description, acceptance criteria) by key, e.g. SCRUM-12")
    .inputSchema(Tool.InputSchema.builder()
        .properties(Tool.InputSchema.Properties.builder()
            .putAdditionalProperty("issue_key", JsonValue.from(Map.of("type", "string")))
            .build())
        .required(List.of("issue_key"))
        .build())
    .build();

MessageCreateParams.Builder params = MessageCreateParams.builder()
    .model("claude-opus-5-5")
    .maxTokens(16000L)
    .system("You are a QA analyst. Read the story and output its acceptance criteria as a numbered list.")
    .addTool(getIssue)
    .addUserMessage("Analyse story SCRUM-12");

while (true) {
    Message response = client.messages().create(params.build());
    params.addMessage(response);                      // keep the assistant turn in history
    if (!response.stopReason().map(r -> r.equals(StopReason.TOOL_USE)).orElse(false)) {
        response.content().forEach(b -> b.text().ifPresent(t -> System.out.println(t.text())));
        break;
    }
    List<ContentBlockParam> results = new ArrayList<>();
    for (ContentBlock block : response.content()) {
        block.toolUse().ifPresent(tu -> {
            String key = /* read "issue_key" from tu._input() */;
            String json = jira.getIssue(key);          // YOUR code
            results.add(ContentBlockParam.ofToolResult(ToolResultBlockParam.builder()
                .toolUseId(tu.id()).content(json).build()));
        });
    }
    params.addMessage(MessageParam.ofUserOfContentBlockParams(results)); // all results in ONE message
}
```

This is a skeleton to *learn from* — fill in the gaps and let the compiler tell you any wrong method names. Things to notice while you build it: the model never touches Jira, your code does; the whole history is resent on each turn; returning all tool results in one message.

**Stretch:** add a second tool `save_file(path, content)` restricted to the `ai/` folder, and have the agent write `ai/stories/SCRUM-12.json`. Then ask yourself why the path restriction matters.

**Revise.** What happens if the tool throws? (Answer: return a `tool_result` with `is_error=true` so the model can recover.) Why is this an *agent* and not a *workflow*?

## Step 15 — Build the pipeline with Claude Code subagents

Now scale up using Claude Code itself as the orchestrator. Each agent is a Markdown file in `.claude/agents/` with frontmatter (`name`, `description`, `tools`, optionally `model`) and a system prompt. Write these **yourself** — the prompt is where most of the quality comes from. Prompt checklist for each: role, inputs (exact file paths), output (exact file + format), rules, what *not* to do.

| File | Tools to allow | Its job | Output |
|---|---|---|---|
| `story-reader.md` | Jira MCP (read), Write | Fetch story + ACs + linked issues; normalise | `ai/stories/<KEY>.json` |
| `test-designer.md` | Read, Write | Design cases using equivalence partitioning, boundary values, negative paths, state transitions; each case traces to an AC | `ai/testcases/<KEY>.md` (table: ID, AC ref, title, preconditions, steps, data, expected, priority, type, automatable?) |
| `coverage-reviewer.md` | Read, Write | Independent review: AC→TC matrix, missing negatives/boundaries, duplicates, unclear expectations; score and verdict | `ai/reviews/<KEY>-review.md` with `APPROVED` or `CHANGES_REQUESTED` |
| `automation-engineer.md` | Read, Write, Edit, Bash(mvn), graphify query, Playwright MCP | Reuse existing page objects (query KB first!), add missing ones, write TestNG tests with `@TestCaseId`; must compile and run | code under `src/` |
| `test-executor.md` | Bash(mvn), Read | Run the suite for the story's tests; summarise | `ai/runs/<date>/results.json` + summary |
| `defect-logger.md` | Read, Write, Jira MCP | Triage failures: product bug vs test bug vs flaky (rerun once, read trace/screenshot); draft bugs; create in Jira **only after approval**; dedupe against open bugs | `ai/defects/<KEY>-defects.md`, Jira Bugs |
| `jira-reporter.md` | Read, Jira MCP | Comment execution summary on the story, link bugs, set label/transition | Jira updated |

Then write a project slash command or skill, `/qa-pipeline SCRUM-12`, that runs them in order with **two human gates**: after the coverage review, and before creating Jira bugs.

Tips you'll learn the hard way otherwise:
- Give the reviewer *different* instructions from the designer — a reviewer that shares the designer's assumptions just agrees with it.
- Feed the reviewer's gaps back to the designer at most 2 rounds, then escalate to you.
- The automation engineer should use the **Playwright MCP** browser to explore the real page and pick locators, then write Java — never guess selectors.
- Put framework conventions in a `CLAUDE.md` at the repo root (where pages live, locator priority, naming, "assertions only in tests") — every agent reads it.

**Checkpoint.** Run `/qa-pipeline` on one story end to end. You should see: story JSON → test cases → review → (you approve) → new tests that compile → run → a bug drafted for something failing (use `problem_user` or `error_user` to get real failures) → Jira comment.

**Revise.** Which steps are deterministic enough to be plain code instead of an agent? (Hint: execution and the Jira comment probably are.)

## Step 16 — Measure the agents (evals)

Create `ai/evals/` with 3 stories whose "golden" test cases you wrote by hand. After changing any agent prompt, rerun the designer + reviewer and compare: AC coverage %, number of negative cases, duplicates. This is how you know a prompt change was an improvement and not just different.

---

# PART C — Knowledge base with graphify

## Step 17 — Build the knowledge graph

**Learn.** graphify turns a folder of code, docs, and images into a queryable knowledge graph. Code is parsed locally with tree-sitter; docs/images are sent to the Anthropic API with your own key — keep secrets out of the folder you index.

**Build.**
1. Install (Python 3.10+; you have 3.11). The PyPI package is named **`graphifyy`** (two y's) while the command is `graphify` — beware look-alike forks; the official repo is `safishamsi/graphify`. Read its README for the current commands, then roughly:
   ```bash
   pip install graphifyy
   ```
   ```bash
   graphify install
   ```
2. Decide what to index (create `knowledge-base/sources/`):
   - framework code (`src/`), `CLAUDE.md`, this guide
   - `ai/stories/`, `ai/testcases/`, `ai/reviews/`, `ai/defects/` (domain knowledge grows with every pipeline run)
   - app notes: a page-by-page description of SauceDemo, the special users and their known behaviours
3. In Claude Code run `/graphify .` (or on the chosen folder) and open the generated graph/report. Explore: which page objects are central? which stories have no tests?
4. Optional always-on mode: `graphify claude install` adds rules + a hook so Claude consults the graph before searching raw files.

**Use it in the pipeline.**
- `automation-engineer` must query the graph for existing page objects/methods before creating new ones (prevents duplicate `LoginPage2`).
- `test-designer` queries past test cases and defects for the same feature (regression awareness).
- `defect-logger` queries past defects to avoid duplicates.
- Re-run graphify after each pipeline run so the knowledge base stays current.

**Revise.** What's the difference between a knowledge graph and plain vector RAG? What would go stale, and how do you refresh it?

---

# Suggested schedule

| Week | Steps | Outcome |
|---|---|---|
| 1 | 1–5 | Clean build, config, parallel-safe factory, page objects, E2E checkout test |
| 2 | 6–10 | Data-driven tests, advanced labs, traces + Allure, traceability JSON, CI |
| 3 | 11–14 | Agent concepts, Jira set up, your hand-written Java agent loop |
| 4 | 15–17 | Full subagent pipeline with human gates, evals, graphify knowledge base |

# Final target layout

```
playwright-lab/
├── pom.xml  testng.xml  smoke.xml  CLAUDE.md  .gitignore
├── .claude/agents/*.md   .claude/commands/qa-pipeline.md
├── .github/workflows/ui-tests.yml
├── docs/LEARNING_GUIDE.md
├── src/main/java/com/learn/qa/
│   ├── annotations/TestCaseId.java
│   ├── config/ConfigReader.java
│   ├── core/PlaywrightFactory.java
│   ├── pages/ (BasePage, LoginPage, InventoryPage, CartPage, Checkout*Page)
│   └── ai/ (StoryReaderAgent.java, JiraClient.java)
├── src/main/resources/config.properties
├── src/test/java/com/learn/qa/
│   ├── base/BaseTest.java
│   ├── tests/ (LoginTest, InventoryTest, CartTest, CheckoutTest)
│   ├── data/LoginData.java
│   ├── listeners/ (TestListener, RetryAnalyzer)
│   └── labs/ (FirstScript, ActionsLab, AssertionsLab, advanced/)
├── src/test/resources/testdata/users.json
├── ai/ (stories, testcases, reviews, runs, defects, evals)
└── knowledge-base/
```

When you finish a step and want a review, ask: *"Review my Step N"* — I'll check your code against the step's checkpoint and the revise questions rather than rewriting it for you.
