# Graph Report - playwright-lab  (2026-12-02)

## Corpus Check
- 111 files · ~53,060 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 13 file(s) not represented in the graph (top: (none) 6, .xml 4, .properties 2)

## Summary
- 729 nodes · 1659 edges · 52 communities (26 shown, 26 thin omitted)
- Extraction: 87% EXTRACTED · 13% INFERRED · 0% AMBIGUOUS · INFERRED: 217 edges (avg confidence: 0.87)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1fca69d6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- org.testng.annotations.Test
- org.testng.annotations.BeforeMethod
- ResultsJsonListener.java
- FakeModel
- JiraClient
- com.microsoft.playwright.Page
- with
- ResultsJsonListener
- score_testcases.py
- PART A — The Playwright framework
- VisualCheckLab.java
- SauceDemo pages
- AssertionsLab.java
- qa-pipeline.md
- Review of KAN-5: Sort products by price (round 2)
- Review of KAN-5: Sort products by price
- PART B — Agentic QA workflow
- NetworkInterceptionLab.java
- test-designer.md
- org.testng.annotations.AfterMethod
- com.microsoft.playwright.Page
- FramesDialogsTabsLab
- Coverage notes
- UploadDownloadLab
- Coverage review for KAN-6: Cart badge reflects item count
- automation-engineer.md
- coverage-reviewer.md
- defect-logger.md
- story-reader.md
- CartBadgeData
- Coverage review for KAN-6: Cart badge reflects item count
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
- Product
- RemoveFrom
- .claude/CLAUDE.md
- run-tests.sh
- com.learn.qa:playwright-lab

## God Nodes (most connected - your core abstractions)
1. `InventoryPage` - 30 edges
2. `InventoryTest` - 28 edges
3. `LoginPage` - 27 edges
4. `JiraClient` - 18 edges
5. `BaseTest` - 18 edges
6. `ConfigReader` - 18 edges
7. `BasePage` - 17 edges
8. `FramesDialogsTabsLab` - 16 edges
9. `UploadDownloadLab` - 15 edges
10. `FakeModel` - 14 edges

## Surprising Connections (you probably didn't know these)
- `Gaps` --references--> `InventoryTest`  [INFERRED]
  ai/reviews/KAN-6-review.md → src/test/java/com/learn/qa/InventoryTest.java
- `How to work` --references--> `InventoryTest`  [INFERRED]
  .claude/agents/automation-engineer.md → src/test/java/com/learn/qa/InventoryTest.java
- `performance_glitch_user` --references--> `InventoryTest`  [INFERRED]
  knowledge-base/saucedemo-users.md → src/test/java/com/learn/qa/InventoryTest.java
- `Step 1 — Clean up the build (pom.xml)` --references--> `LoginTest`  [INFERRED]
  docs/LEARNING_GUIDE.md → src/test/java/com/learn/qa/LoginTest.java
- `Step 4 — Browser lifecycle that is safe in parallel` --references--> `LoginTest`  [INFERRED]
  docs/LEARNING_GUIDE.md → src/test/java/com/learn/qa/LoginTest.java

## Import Cycles
- None detected.

## Communities (52 total, 26 thin omitted)

### Community 0 - "org.testng.annotations.Test"
Cohesion: 0.11
Nodes (9): Coverage matrix, Round 1 gaps: resolution check, Inputs (read before writing any code), Step 5 — Page Object Model, InventoryPage, LoginPage, InventoryTest, SoftAssertLab (+1 more)

### Community 3 - "FakeModel"
Cohesion: 0.06
Nodes (20): ContentBlock, Text, ToolResult, ToolUse, FakeModel, Model, ModelResponse, StopReason (+12 more)

### Community 4 - "JiraClient"
Cohesion: 0.08
Nodes (7): Never, Steps, GetJiraIssueTool, JiraClient, JiraReporter, Defect, JiraReporterTest

### Community 5 - "com.microsoft.playwright.Page"
Cohesion: 0.09
Nodes (6): BasePage, CartPage, CheckoutCompletePage, CheckoutInfoPage, CheckoutOverviewPage, ProductDetailPage

### Community 6 - "with"
Cohesion: 0.05
Nodes (37): concurrency, cancel-in-progress, group, SUITE, suite, jobs, test, name (+29 more)

### Community 7 - "ResultsJsonListener"
Cohesion: 0.08
Nodes (18): Defects for KAN-5, TC-KAN-5-05 [error_user] Price sort fails with "Sorting is broken!" alert and list stays on "Name (A to Z)", TC-KAN-5-05 [problem_user] Price sort does nothing: list and sort label stay on "Name (A to Z)", TC-KAN-5-05 [visual_user] Product list shows wrong, random prices, so price-sorted list is not in price order, Defects for KAN-6, TC-KAN-6-09 [error_user] Add to cart fails for Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red), and Remove fails for every product (uncaught "Failed to add/remove item" errors, no alert), TC-KAN-6-09 [problem_user] Add to cart silently does nothing for Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red), and Remove silently does nothing for every product, ai/ — agent pipeline hand-offs (+10 more)

### Community 8 - "score_testcases.py"
Cohesion: 0.16
Nodes (8): main(), main(), previous_rows(), ac_ids(), cells(), md_table(), score(), words()

### Community 9 - "PART A — The Playwright framework"
Cohesion: 0.07
Nodes (16): PART A — The Playwright framework, Step 10 — CI, Step 1 — Clean up the build (pom.xml), Step 2 — testng.xml and TestNG essentials, Step 3 — Configuration, Step 4 — Browser lifecycle that is safe in parallel, Step 6 — Test data and DataProviders, Step 7 — Advanced Playwright you should be able to explain in an interview (+8 more)

### Community 10 - "VisualCheckLab.java"
Cohesion: 0.32
Nodes (3): ImageDiff, Result, VisualCheckLab

### Community 11 - "SauceDemo pages"
Cohesion: 0.08
Nodes (21): knowledge-base/, Rules for keeping it trustworthy, What belongs here (and what does not), Cart: `/cart.html`, Checkout, complete: `/checkout-complete.html`, Checkout, overview: `/checkout-step-two.html`, Checkout, your information: `/checkout-step-one.html`, Header (every logged-in page) (+13 more)

### Community 12 - "AssertionsLab.java"
Cohesion: 0.18
Nodes (3): ActionsLab, AssertionsLab, FirstScript

### Community 13 - "qa-pipeline.md"
Cohesion: 0.20
Nodes (9): 1. Story reader, 2–3. Test designer ⇄ coverage reviewer (max 2 rounds), 4. Automation engineer, 5. Test executor, 6. Defect logger, 7. Jira reporter, Finish, 🧑 GATE 1 — human approves the test design (+1 more)

### Community 15 - "Review of KAN-5: Sort products by price (round 2)"
Cohesion: 0.33
Nodes (5): Coverage matrix, Gaps, Review of KAN-5: Sort products by price (round 2), Round, Score

### Community 16 - "Review of KAN-5: Sort products by price"
Cohesion: 0.33
Nodes (5): Coverage matrix, Gaps, Review of KAN-5: Sort products by price, Round, Score

### Community 18 - "PART B — Agentic QA workflow"
Cohesion: 0.14
Nodes (13): Final target layout, PART B — Agentic QA workflow, PART C — Knowledge base with graphify, Playwright (Java + TestNG) + Agentic QA Workflow — Build-It-Yourself Guide, Step 11 — Agent concepts (read before building), Step 12 — Architecture of the pipeline, Step 13 — Set up Jira (free) and connect it, Step 14 — Build ONE agent by hand in Java (to truly understand the loop) (+5 more)

### Community 20 - "test-designer.md"
Cohesion: 0.33
Nodes (5): EVAL MODE (only when the task says "EVAL MODE"), How to design, Inputs (read all of them before writing), Never, Output: `ai/testcases/<KEY>.md`

### Community 24 - "Coverage notes"
Cohesion: 0.29
Nodes (6): Assumptions, Changes in round 2 (mapped to the round 1 review gaps), Coverage notes, Deliberately left out (questions for the product owner), Gate 1 decisions, Test cases for KAN-6: Cart badge reflects item count

### Community 27 - "Coverage review for KAN-6: Cart badge reflects item count"
Cohesion: 0.33
Nodes (5): Coverage matrix, Coverage review for KAN-6: Cart badge reflects item count, Gaps, Round, Score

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

### Community 32 - "CartBadgeData"
Cohesion: 0.27
Nodes (4): CartBadgeData, ReturnFromCart, BROWSER_BACK, CONTINUE_SHOPPING

### Community 33 - "Coverage review for KAN-6: Cart badge reflects item count"
Cohesion: 0.40
Nodes (4): Coverage review for KAN-6: Cart badge reflects item count, Gaps, Round, Score

### Community 34 - "test-executor.md"
Cohesion: 0.50
Nodes (3): Input, Never, What to do

### Community 48 - "RemoveFrom"
Cohesion: 0.50
Nodes (4): RemoveFrom, CART_PAGE, DETAIL_PAGE, PRODUCTS_PAGE

## Knowledge Gaps
- **10 isolated node(s):** `CART_PAGE`, `DETAIL_PAGE`, `PRODUCTS_PAGE`, `BROWSER_BACK`, `CONTINUE_SHOPPING` (+5 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 236 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **26 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `PART A — The Playwright framework` connect `PART A — The Playwright framework` to `org.testng.annotations.Test`, `PART B — Agentic QA workflow`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `InventoryTest` (e.g. with `Coverage matrix` and `Gaps`) actually correct?**
  _`InventoryTest` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CART_PAGE`, `DETAIL_PAGE`, `PRODUCTS_PAGE` to the rest of the system?**
  _10 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `org.testng.annotations.Test` be split into smaller, more focused modules?**
  _Cohesion score 0.11052631578947368 - nodes in this community are weakly interconnected._
- **Why does `ResultsJsonListener` connect `ResultsJsonListener` to `PART A — The Playwright framework`, `ResultsJsonListener.java`, `com.microsoft.playwright.Page`?**
  _High betweenness centrality (0.036) - this node is a cross-community bridge._
- **Should `ResultsJsonListener.java` be split into smaller, more focused modules?**
  _Cohesion score 0.0664451827242525 - nodes in this community are weakly interconnected._
- **Why does `Step 5 — Page Object Model` connect `org.testng.annotations.Test` to `PART A — The Playwright framework`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._