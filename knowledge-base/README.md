# knowledge-base/

Domain knowledge about the application under test (https://www.saucedemo.com) that exists **nowhere
else in the repo**: how the pages behave, what the special users do, which oddities are known bugs.
Agents read these notes before designing tests or triaging failures, so they start from what we
already know instead of rediscovering it.

| File | Contents |
|---|---|
| [saucedemo-pages.md](saucedemo-pages.md) | Every page: URL, purpose, key elements, the locators our page objects use, known behaviours |
| [saucedemo-users.md](saucedemo-users.md) | The six test users and their known behaviours, with evidence and bug links |

## What belongs here (and what does not)

- **Yes:** facts about the app that a tester learns by using it: behaviours, quirks, known bugs,
  catalogue data, error texts.
- **No copies of code or `ai/` files.** graphify indexes the whole repository in place
  (`graphify update .`), so copies would only go stale. Link to the real file instead.
- **No secrets** (passwords other than SauceDemo's public demo password, tokens, keys).

## Rules for keeping it trustworthy

1. Every behaviour is marked **Verified** (with evidence: a test, run, trace, or Jira key and a date)
   or **Reported, not verified here** (common knowledge we have not reproduced yet).
2. When a pipeline run confirms or contradicts a note, update the note and its evidence.
3. Agents may *read* these notes; changes go through a human (like any other knowledge source).

> First version drafted by Claude on 2026-11-30 from this project's page objects, test data and the
> KAN-5 runs. A human QA should review it.
