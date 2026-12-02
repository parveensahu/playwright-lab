# ai/ — agent pipeline hand-offs

Every agent in the QA pipeline reads its input from a file here and writes its output to a file here.
Nothing is passed "in memory" between agents, so every hand-off can be reviewed like a pull request,
debugged one step at a time, and rerun on its own.

```
Jira story ─> 1 Story Reader ─> 2 Test Designer ─> 3 Coverage Reviewer ─(HUMAN GATE 1)─> 4 Automation Engineer
                                      ▲                 │ gaps (max 2 rounds)
                                      └─────────────────┘
4 ─> 5 Executor ─> 6 Defect Logger ─(HUMAN GATE 2)─> 7 Jira Reporter ─> Jira
```

## Folders and owners

| Folder | File | Written by | Read by |
|----|----|----|----|
| `stories/` | `<KEY>.json` | 1 Story Reader | 2, 3, 6 |
| `testcases/` | `<KEY>.md` | 2 Test Designer | 3, 4, human |
| `reviews/` | `<KEY>-review.md` | 3 Coverage Reviewer | 2 (if changes requested), human |
| `runs/` | `<YYYY-MM-DD>/results.json` | 5 Executor (copy of `target/results/results.json`) | 6, 7 |
| `defects/` | `<KEY>-defects.md` | 6 Defect Logger | human, 7 |
| `evals/` | `<KEY>/story.json` + `<KEY>/golden-testcases.md` | a human, by hand | eval runs (Step 16) |

`<KEY>` is the Jira issue key, e.g. `SCRUM-4`.

## Rules for every agent


1. **Read and draft only.** Only the Jira Reporter writes to Jira, and only after human gate 2.
   Nothing outside this repo changes before a human approves.
2. **Fail loudly.** If an input file is missing or malformed, stop and say which file and why. Never guess.
3. **Stick to the formats below.** Later agents and scripts parse them. Add fields if needed; never rename or remove one.
4. **Trace everything.** Each test case references an acceptance criterion (`AC1`); each test case ID
   (`TC-SCRUM-4-02`) is reused verbatim in the Java `@TestCaseId` annotation (see `results.json`).
5. **Follow** `CLAUDE.md` at the repo root for framework conventions (page objects, locator priority, assertions only in tests).

## Formats (contracts)

### `stories/<KEY>.json` (Story Reader)

```json
{
  "key": "SCRUM-4",
  "summary": "Checkout requires first name, last name and postal code",
  "description": "As a shopper ...",
  "acceptanceCriteria": [
    { "id": "AC1", "given": "items in the cart", "when": "I complete checkout with valid details", "then": "I see 'Thank you for your order!'" },
    { "id": "AC2", "given": "items in the cart", "when": "I continue without a first name", "then": "I see 'First Name is required'" }
  ],
  "linkedIssues": ["SCRUM-3"],
  "fetchedAt": "2026-11-29T10:00:00Z"
}
```

### `testcases/<KEY>.md` (Test Designer)

One Markdown table. Every acceptance criterion must be covered by at least one test case.

```
| ID            | AC  | Title                         | Preconditions        | Steps                                   | Data                 | Expected                     | Priority | Type     | Automatable |
|---------------|-----|-------------------------------|----------------------|-----------------------------------------|----------------------|------------------------------|----------|----------|-------------|
| TC-SCRUM-4-01 | AC1 | Purchase with valid details   | standard_user, 2 items | 1. Open cart 2. Checkout 3. Fill 4. Finish | Ada/Lovelace/12345 | "Thank you for your order!"  | High     | Positive | Yes         |
| TC-SCRUM-4-02 | AC2 | Missing first name is blocked | standard_user, 1 item  | 1. Open cart 2. Checkout 3. Leave first name empty 4. Continue | ""/Lovelace/12345 | "First Name is required" | High | Negative | Yes |
```

* `Type`: Positive | Negative | Boundary | State
* `Priority`: High | Medium | Low
* IDs: `TC-<KEY>-NN`, never reused for a different case

### `reviews/<KEY>-review.md` (Coverage Reviewer)

Sections, in this order:


1. **Coverage matrix**: one row per AC, listing the TC IDs that cover it
2. **Gaps**: missing negatives, boundaries, states; unclear expected results; duplicates
3. **Score**: 0–10 with a one-line reason
4. **Last line, exactly one of** (scripts read this line):

   ```
   VERDICT: APPROVED
   VERDICT: CHANGES_REQUESTED
   ```

### `runs/<YYYY-MM-DD>/results.json` (Executor)

An unchanged copy of `target/results/results.json` (schemaVersion 1), written by
`ResultsJsonListener`. Fields: `story`, `testCase`, `method`, `dataRow`, `status`, `durationMs`,
`errorType`, `error`, `screenshot`, `trace`, `attempts` (1 = no retry) and `flaky` (true when the
test failed and then passed on a retry: a PASSED status with `flaky: true` is NOT a clean pass).
`summary.flaky` counts them. See `src/test/java/com/learn/qa/listeners/ResultsJsonListener.java`.

### `defects/<KEY>-defects.md` (Defect Logger)

One section per failed test case:

```
## TC-SCRUM-4-01 — Purchase with valid details

- Classification: PRODUCT_BUG | TEST_BUG | FLAKY | ENVIRONMENT
- Evidence: trace target/traces/....zip, screenshot target/screenshots/....png
- Rerun result: failed again | passed on rerun
- Steps to reproduce: ...
- Expected / Actual: ...
- Suggested severity: Blocker | Critical | Major | Minor
- Duplicate of: SCRUM-NN (if an open bug already matches) | none
- Status: DRAFT (awaiting human approval)
```

Only `PRODUCT_BUG` entries become Jira bugs. `ENVIRONMENT` (e.g. HTTP 429, site down) and `TEST_BUG`
(e.g. broken locator) are fixed in the pipeline or the framework, never filed against the product.

## Limits

* Reviewer to designer: at most **2** rounds of changes, then escalate to a human.
* Defect Logger reruns a failure **once** before classifying it as a product bug.
* Secrets (Jira token, API keys) come from environment variables only, never from files in this folder.


