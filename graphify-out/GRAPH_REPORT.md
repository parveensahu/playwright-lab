# Graph Report - playwright-lab  (2026-11-30)

## Corpus Check
- 93 files · ~39,180 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: (none) 6, .xml 4, .properties 2)

## Summary
- 622 nodes · 1384 edges · 45 communities (20 shown, 25 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 129 edges (avg confidence: 0.86)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2dc76c0f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- org.testng.annotations.Test
- InspectorLab.java
- ResultsJsonListener.java
- FakeModel
- JiraClient
- com.microsoft.playwright.Page
- with
- ResultsJsonListener
- score_testcases.py
- PART A — The Playwright framework
- VisualCheckLab.java
- org.testng.annotations.AfterMethod
- AssertionsLab.java
- qa-pipeline.md
- SaveFileTool
- Review of KAN-5: Sort products by price (round 2)
- Review of KAN-5: Sort products by price
- ApiTestingLab.java
- ConfigReader
- test-designer.md
- NetworkInterceptionLab.java
- FramesDialogsTabsLab
- WaitForNetworkLab.java
- automation-engineer.md
- coverage-reviewer.md
- defect-logger.md
- story-reader.md
- test-executor.md
- Test cases for KAN-5: Sort products by price
- Test cases for KAN-5: Sort products by price
- Test cases for KAN-5: Sort products by price
- Test cases for KAN-6: Cart badge reflects item count
- Test cases for KAN-6: Cart badge reflects item count
- Test cases for KAN-6: Cart badge reflects item count
- Test cases for KAN-7: Checkout requires buyer details
- Test cases for KAN-7: Checkout requires buyer details
- Test cases for KAN-7: Checkout requires buyer details
- Coverage notes
- playwright-lab — learning project
- store-jira-token.sh
- .claude/CLAUDE.md
- run-tests.sh
- com.learn.qa:playwright-lab

## God Nodes (most connected - your core abstractions)
1. `LoginPage` - 33 edges
2. `BaseTest` - 20 edges
3. `InventoryPage` - 20 edges
4. `ConfigReader` - 19 edges
5. `JiraClient` - 18 edges
6. `TestCaseId` - 17 edges
7. `FramesDialogsTabsLab` - 16 edges
8. `UploadDownloadLab` - 15 edges
9. `FakeModel` - 14 edges
10. `PlaywrightFactory` - 14 edges

## Surprising Connections (you probably didn't know these)
- `How to work` --references--> `InventoryTest`  [INFERRED]
  .claude/agents/automation-engineer.md → src/test/java/com/learn/qa/InventoryTest.java
- `Step 1 — Clean up the build (pom.xml)` --references--> `LoginTest`  [INFERRED]
  docs/LEARNING_GUIDE.md → src/test/java/com/learn/qa/LoginTest.java
- `Step 4 — Browser lifecycle that is safe in parallel` --references--> `LoginTest`  [INFERRED]
  docs/LEARNING_GUIDE.md → src/test/java/com/learn/qa/LoginTest.java
- `Step 9 — Traceability: link every test to a Jira key` --references--> `TestListener`  [INFERRED]
  docs/LEARNING_GUIDE.md → src/test/java/com/learn/qa/listeners/TestListener.java
- `Inputs (read before writing any code)` --references--> `BaseTest`  [INFERRED]
  .claude/agents/automation-engineer.md → src/test/java/com/learn/qa/base/BaseTest.java

## Import Cycles
- None detected.

## Communities (45 total, 25 thin omitted)

### Community 0 - "org.testng.annotations.Test"
Cohesion: 0.09
Nodes (11): Inputs (read before writing any code), Step 5 — Page Object Model, TestCaseId, InventoryPage, LoginPage, BaseTest, CheckoutTest, InventoryTest (+3 more)

### Community 1 - "InspectorLab.java"
Cohesion: 0.30
Nodes (3): PlaywrightFactory, InspectorLab, StorageStateLab

### Community 2 - "ResultsJsonListener.java"
Cohesion: 0.08
Nodes (3): Product, LoginData, SortData

### Community 3 - "FakeModel"
Cohesion: 0.07
Nodes (19): ContentBlock, Text, ToolResult, ToolUse, FakeModel, Model, ModelResponse, StopReason (+11 more)

### Community 4 - "JiraClient"
Cohesion: 0.08
Nodes (7): Never, Steps, GetJiraIssueTool, JiraClient, JiraReporter, Defect, JiraReporterTest

### Community 5 - "com.microsoft.playwright.Page"
Cohesion: 0.11
Nodes (6): BasePage, CartPage, CheckoutCompletePage, CheckoutInfoPage, CheckoutOverviewPage, UploadDownloadLab

### Community 6 - "with"
Cohesion: 0.05
Nodes (37): concurrency, cancel-in-progress, group, SUITE, suite, jobs, test, name (+29 more)

### Community 7 - "ResultsJsonListener"
Cohesion: 0.09
Nodes (15): Defects for KAN-5, TC-KAN-5-05 [error_user] Price sort fails with "Sorting is broken!" alert and list stays on "Name (A to Z)", TC-KAN-5-05 [problem_user] Price sort does nothing: list and sort label stay on "Name (A to Z)", TC-KAN-5-05 [visual_user] Product list shows wrong, random prices, so price-sorted list is not in price order, ai/ — agent pipeline hand-offs, `defects/<KEY>-defects.md` (Defect Logger), Folders and owners, Formats (contracts) (+7 more)

### Community 8 - "score_testcases.py"
Cohesion: 0.16
Nodes (8): main(), main(), previous_rows(), ac_ids(), cells(), md_table(), score(), words()

### Community 9 - "PART A — The Playwright framework"
Cohesion: 0.06
Nodes (24): Final target layout, PART A — The Playwright framework, PART B — Agentic QA workflow, PART C — Knowledge base with graphify, Playwright (Java + TestNG) + Agentic QA Workflow — Build-It-Yourself Guide, Step 10 — CI, Step 11 — Agent concepts (read before building), Step 12 — Architecture of the pipeline (+16 more)

### Community 10 - "VisualCheckLab.java"
Cohesion: 0.25
Nodes (3): ImageDiff, Result, VisualCheckLab

### Community 13 - "qa-pipeline.md"
Cohesion: 0.20
Nodes (9): 1. Story reader, 2–3. Test designer ⇄ coverage reviewer (max 2 rounds), 4. Automation engineer, 5. Test executor, 6. Defect logger, 7. Jira reporter, Finish, 🧑 GATE 1 — human approves the test design (+1 more)

### Community 15 - "Review of KAN-5: Sort products by price (round 2)"
Cohesion: 0.33
Nodes (5): Coverage matrix, Gaps, Review of KAN-5: Sort products by price (round 2), Round, Score

### Community 16 - "Review of KAN-5: Sort products by price"
Cohesion: 0.33
Nodes (5): Coverage matrix, Gaps, Review of KAN-5: Sort products by price, Round, Score

### Community 20 - "test-designer.md"
Cohesion: 0.33
Nodes (5): EVAL MODE (only when the task says "EVAL MODE"), How to design, Inputs (read all of them before writing), Never, Output: `ai/testcases/<KEY>.md`

### Community 28 - "automation-engineer.md"
Cohesion: 0.40
Nodes (4): Failing tests are allowed: lying tests are not, How to work, Never, Reply with

### Community 29 - "coverage-reviewer.md"
Cohesion: 0.40
Nodes (4): Check, in this order, Inputs, Never, Output: `ai/reviews/<KEY>-review.md`

### Community 30 - "defect-logger.md"
Cohesion: 0.40
Nodes (4): Inputs, Never, Output: `ai/defects/<KEY>-defects.md`, Triage each failure

### Community 31 - "story-reader.md"
Cohesion: 0.40
Nodes (4): Input, Never, Rules, What to do

### Community 34 - "test-executor.md"
Cohesion: 0.50
Nodes (3): Input, Never, What to do

## Knowledge Gaps
- **5 isolated node(s):** `END_TURN`, `TOOL_USE`, `ASSISTANT`, `USER`, `com.learn.qa:playwright-lab`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 194 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **25 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PART A — The Playwright framework` connect `PART A — The Playwright framework` to `org.testng.annotations.Test`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **What connects `END_TURN`, `TOOL_USE`, `ASSISTANT` to the rest of the system?**
  _5 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `org.testng.annotations.Test` be split into smaller, more focused modules?**
  _Cohesion score 0.08842105263157894 - nodes in this community are weakly interconnected._
- **Why does `BaseTest` connect `org.testng.annotations.Test` to `ResultsJsonListener`, `PART A — The Playwright framework`, `VisualCheckLab.java`, `org.testng.annotations.AfterMethod`, `UploadDownloadLab.java`, `ConfigReader`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `ResultsJsonListener.java` be split into smaller, more focused modules?**
  _Cohesion score 0.07539118065433854 - nodes in this community are weakly interconnected._
- **Why does `ResultsJsonListener` connect `ResultsJsonListener` to `org.testng.annotations.Test`, `ResultsJsonListener.java`, `ConfigReader`?**
  _High betweenness centrality (0.040) - this node is a cross-community bridge._
- **Should `FakeModel` be split into smaller, more focused modules?**
  _Cohesion score 0.07130333138515488 - nodes in this community are weakly interconnected._