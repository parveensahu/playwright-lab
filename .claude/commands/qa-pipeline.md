---
description: Run the full QA pipeline for one Jira story (read -> design -> review -> GATE 1 -> automate -> run -> triage -> GATE 2 -> report to Jira)
argument-hint: <JIRA-KEY e.g. KAN-6>
---

Run the QA pipeline for Jira story **$ARGUMENTS**. You are the orchestrator: you run the subagents in
order, check each hand-off file exists and is sane before continuing, and STOP at the two human gates.
Follow `ai/README.md` for every file contract. Keep the human informed with a one-line status after each step.

If no key was given, stop and ask for one.

## 1. Story reader
Run the `story-reader` agent for $ARGUMENTS. If it reports that the Atlassian tools are unavailable,
fall back to the deterministic Java reader:
`zsh -ic 'mvn -q compile exec:java -Dexec.mainClass=com.learn.qa.ai.StoryReaderAgent -Dexec.args="$ARGUMENTS"'`
Check: `ai/stories/$ARGUMENTS.json` exists and has at least one acceptance criterion; otherwise stop
and tell the human the story is not ready for test design.

## 2–3. Test designer ⇄ coverage reviewer (max 2 rounds)
Run `test-designer`, then `coverage-reviewer`. Read the LAST line of `ai/reviews/$ARGUMENTS-review.md`.
- `VERDICT: CHANGES_REQUESTED` in round 1: rename the review to `$ARGUMENTS-review-round1.md`, rerun
  `test-designer` (it reads the review), then `coverage-reviewer` for round 2.
- After round 2, never start a round 3: whatever the verdict, go to gate 1 and say "escalated".

## 🧑 GATE 1 — human approves the test design
Show the human: the coverage matrix, the score, the top gaps, and any scope questions raised by the
designer or reviewer. Ask (AskUserQuestion) whether to: approve and automate / send back for one more
designer round (only if fewer than 2 rounds were used) / stop. Record their decisions verbatim; if they
answer scope questions, pass those answers to later agents as "Gate 1 decisions".
Do NOT continue without an explicit approval.

## 4. Automation engineer
Run `automation-engineer` with the Gate 1 decisions. Then show the human `git diff --stat` and the
per-TC PASS/FAIL table it reports, and mention anything it flagged for review.

## 5. Test executor
Run `test-executor` for $ARGUMENTS (it runs `scripts/run-tests.sh testng.xml` and archives
`ai/runs/<date>/results.json`). If there are no failures for the story, skip to step 7 (report only).

## 6. Defect logger
Run `defect-logger` for $ARGUMENTS. Check that `ai/defects/$ARGUMENTS-defects.md` exists and every
section has `Status: DRAFT`.

## 🧑 GATE 2 — human approves what goes to Jira
Show the defects summary table (classification, rows, severity, duplicate check). Ask which PRODUCT_BUG
sections to file. For each one the human approves (and only those), change that section's line to
`- Status: APPROVED` with the Edit tool. Never approve TEST_BUG / FLAKY / ENVIRONMENT sections as bugs:
report them as follow-ups for the framework instead.
Do NOT continue without an explicit answer. "File none" is a valid answer (the run is still reported).

## 7. Jira reporter
Run `jira-reporter` for $ARGUMENTS: first the dry run (show it), then, because the human answered gate 2,
tell it the human approved applying. Report the created bug keys, the comment, and the label.

## Finish
Run `graphify update .` (local, no model) so the knowledge graph includes the code and ai/ files this
run added. Then summarise: story, cases designed/automated, pass/fail, bugs filed (keys + links
https://nagarro-team-qe514jou.atlassian.net/browse/<key>), follow-ups for test/flaky/environment issues,
and remind the human to review and commit (never commit or push yourself).
