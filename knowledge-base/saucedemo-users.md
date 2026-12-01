# SauceDemo users

All users share the public demo password `secret_sauce`. SauceDemo builds **deliberate bugs** into
some accounts so testers can practise finding them. A failure for these users is usually a real
(intended) product bug, not a test problem, but it still needs evidence before it is called one.

| User | Logs in? | Summary |
|---|---|---|
| `standard_user` | yes | The reference user: everything works. Use for happy paths and baselines. |
| `locked_out_user` | **no** | Login is refused. Use for negative login tests only. |
| `problem_user` | yes | Sorting is ignored; other features reported broken. |
| `performance_glitch_user` | yes | Correct, but slow (login takes several seconds). |
| `error_user` | yes | Some actions raise a JavaScript alert ("... is broken!"). |
| `visual_user` | yes | Layout and data glitches: wrong, random prices; visual differences. |

---

## standard_user

- **Verified:** all suites pass with this user (CI green, run 46303704318, 2026-11-30).
- **Verified:** visual baseline `src/test/resources/visual-baselines/inventory-standard-user.png` (Lab 8).

## locked_out_user

- **Verified:** login shows `Sorry, this user has been locked out` and stays on the login page
  (`LoginTest.invalidLoginShowsError`, row "locked out user").
- Cannot reach any other page, so exclude it from tests that need a logged-in user.

## problem_user

- **Verified (bug KAN-8, filed 2026-11-29 after gate 2):** choosing "Price (low to high)" or
  "Price (high to low)" does nothing: the label stays "Name (A to Z)" and the list stays in name
  order; no error is shown. Reproduced on rerun. Evidence: `ai/defects/KAN-5-defects.md`.
- Reported, not verified here: product images are wrong (the same image on every card); some
  checkout fields misbehave (e.g. the last name field).

## performance_glitch_user

- **Verified:** login is slow (about 5 s on 2026-11-29). With extra wait on the next page (not a longer
  global timeout) sorting and the inventory are correct (`InventoryTest` TC-KAN-5-05 rows pass,
  `ParallelTest.performanceGlitchUser`).
- Triage hint: a timeout for this user is more likely a waiting problem in the test than a product bug.

## error_user

- **Verified (draft defect, not filed):** choosing a price sort shows an alert
  `Sorting is broken! This error has been reported to Backtrace.` and the list stays in name order.
  Playwright auto-dismisses alerts, so tests must register `page.onDialog(...)` before the action
  (Lab 5) or they will not see it. Evidence: `ai/defects/KAN-5-defects.md`.
- Reported, not verified here: some add/remove-to-cart and checkout actions fail with similar alerts.

## visual_user

- **Verified (draft defect, not filed):** prices shown on the inventory page are wrong and **change
  on every page load** (e.g. Fleece Jacket $72.19, then $26.52; real $49.99). Names and sort label
  are correct, so a price-sorted list is not in price order. Evidence: `ai/defects/KAN-5-defects.md`.
- **Verified (Lab 8 visual diff):** wrong product image on the Backpack card, misplaced cart icon,
  different menu icon, product titles rendered differently compared with `standard_user`
  (`target/visual/visual_user-diff.png`).
- Triage hint: exact-price assertions always fail for this user; visual comparisons need masking or
  a per-user expectation.

---

## Triage cheat-sheet (for defect-logger)

| Symptom | First suspect |
|---|---|
| Sort ignored, label unchanged, no error, `problem_user` | Known bug KAN-8: duplicate, don't file again |
| Alert "... is broken!", `error_user` | Known (draft) error_user bug: link to it |
| Random/wrong prices, `visual_user` | Known (draft) visual_user bug: link to it |
| Timeout, `performance_glitch_user` | Test waiting problem (TEST_BUG) unless it also fails for `standard_user` |
| Setup timeout loading the site, any user | ENVIRONMENT (site/network), rerun first |
| Fails for `standard_user` too | Not a special-user quirk: investigate as a real regression |
