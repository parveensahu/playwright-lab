# Defects for KAN-6

Source run: ai/runs/2026-12-02/results.json (chromium, https://www.saucedemo.com). 2 KAN-6 failures, both in TC-KAN-6-09 (`InventoryTest.badgeCountsForKnownIssueUsers`, known-issue check per Gate 1 decision 2). Rerun once with `mvn -q test -Dtest=InventoryTest#badgeCountsForKnownIssueUsers`: both rows failed again at exactly the same 20 soft-assert steps per row. KAN-5 failures in the same run belong to another story and are not triaged here.

| Defect | Classification | Rows |
|--------|----------------|------|
| TC-KAN-6-09 [error_user] Add to cart fails for 3 of 6 products and Remove fails for every product, with uncaught JS errors and no alert | PRODUCT_BUG | error_user |
| TC-KAN-6-09 [problem_user] Add to cart silently does nothing for 3 of 6 products and Remove silently does nothing for every product | PRODUCT_BUG | problem_user |

Notes for the pipeline (not product defects):
- results.json shows only the first soft-assert message per row (the `ResultsJsonListener.shorten()` issue already noted in ai/defects/KAN-5-defects.md). The full list of failed steps is in target/surefire-reports/TestSuite.txt (original run) and target/surefire-reports/com.learn.qa.InventoryTest.txt (rerun).
- The 3 "click failed: Timeout 15000ms exceeded" lines per row (remove 3/6 Bolt T-Shirt, 4/6 Fleece Jacket, 6/6 Test.allTheThings() T-Shirt (Red)) are a consequence of the failed adds: those cards never show a "Remove" button, so there is nothing to click. They are not a separate defect and not a test bug. Together with the 5 s assertion waits they explain the ~131 s duration per row.
- No dialog was recorded by the test's `onDialog` listener in either row, and neither trace (original or rerun) contains a dialog event. The error_user failures show up as uncaught page errors (`pageError` events) instead. Both users also log console 401 errors from events.backtrace.io (the app's error-reporting telemetry). They appear for both users and do not affect the cart.

## TC-KAN-6-09 [error_user] Add to cart fails for Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red), and Remove fails for every product (uncaught "Failed to add/remove item" errors, no alert)

- Classification: PRODUCT_BUG
- Rows: error_user
- Evidence: screenshot target/screenshots/InventoryTest.badgeCountsForKnownIssueUsers-error_user-1796157260178.png (end state: badge "3"; Backpack, Bike Light, Onesie read "Remove"; Bolt T-Shirt, Fleece Jacket, Test.allTheThings() T-Shirt (Red) read "Add to cart"), trace target/traces/InventoryTest.badgeCountsForKnownIssueUsers-error_user-1796157260178.zip (6 BrowserContext pageError events: 3 x "Error: Failed to add item to the cart." and 3 x "Error: Failed to remove item from cart." from https://www.saucedemo.com/assets/index-_YRElQXA.js; 0 dialog events); rerun evidence target/screenshots/InventoryTest.badgeCountsForKnownIssueUsers-error_user-1796184814930.png, target/traces/InventoryTest.badgeCountsForKnownIssueUsers-error_user-1796184814930.zip (same 3 add + 3 remove pageErrors, 0 dialogs)
- Rerun result: failed again
- Steps to reproduce: 1. Open https://www.saucedemo.com in a fresh browser session (no cookies, no local storage) 2. Log in as error_user / secret_sauce 3. Open the browser DevTools console 4. On the Products page click "Add to cart" on, in this order, Sauce Labs Backpack, Sauce Labs Bike Light, Sauce Labs Bolt T-Shirt, Sauce Labs Fleece Jacket, Sauce Labs Onesie, Test.allTheThings() T-Shirt (Red), and note the cart badge and the card button after each click 5. Click "Remove" on every card that shows "Remove" (Backpack, Bike Light, Onesie) and note the badge and button after each click
- Expected / Actual: Expected each "Add to cart" click raises the badge by 1 (1, 2, 3, 4, 5, 6) and turns the button into "Remove"; each "Remove" click lowers the badge by 1 down to no badge and turns the button back into "Add to cart"; no error is shown (TC-KAN-6-09 Expected, story KAN-6 AC1-AC3) / Actual: adding Backpack, Bike Light and Onesie works (badge 1, 2, 3), but clicking "Add to cart" on Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red) does nothing (badge unchanged, button still "Add to cart"), so the badge ends at "3" instead of "6"; clicking "Remove" on Backpack, Bike Light and Onesie also does nothing (badge stays "3", buttons stay "Remove"), so the cart can never be emptied from the products page; each failed click throws an uncaught JS error ("Failed to add item to the cart." / "Failed to remove item from cart.") in the console; no alert or other message is shown to the shopper
- Suggested severity: Major
- Duplicate of: not checked (Jira tools unavailable)
- Status: FILED
- Jira: KAN-9

## TC-KAN-6-09 [problem_user] Add to cart silently does nothing for Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red), and Remove silently does nothing for every product

- Classification: PRODUCT_BUG
- Rows: problem_user
- Evidence: screenshot target/screenshots/InventoryTest.badgeCountsForKnownIssueUsers-problem_user-1796157260178.png (end state: badge "3"; Backpack, Bike Light, Onesie read "Remove"; Bolt T-Shirt, Fleece Jacket, Test.allTheThings() T-Shirt (Red) read "Add to cart"; every card shows the same dog image), trace target/traces/InventoryTest.badgeCountsForKnownIssueUsers-problem_user-1796157260178.zip (0 dialog events, 0 pageError events; the only console errors are backtrace.io 401s); rerun evidence target/screenshots/InventoryTest.badgeCountsForKnownIssueUsers-problem_user-1796184814930.png, target/traces/InventoryTest.badgeCountsForKnownIssueUsers-problem_user-1796184814930.zip (same: 0 dialogs, 0 pageErrors)
- Rerun result: failed again
- Steps to reproduce: 1. Open https://www.saucedemo.com in a fresh browser session (no cookies, no local storage) 2. Log in as problem_user / secret_sauce 3. On the Products page click "Add to cart" on, in this order, Sauce Labs Backpack, Sauce Labs Bike Light, Sauce Labs Bolt T-Shirt, Sauce Labs Fleece Jacket, Sauce Labs Onesie, Test.allTheThings() T-Shirt (Red), and note the cart badge and the card button after each click 4. Click "Remove" on every card that shows "Remove" (Backpack, Bike Light, Onesie) and note the badge and button after each click
- Expected / Actual: Expected each "Add to cart" click raises the badge by 1 (1, 2, 3, 4, 5, 6) and turns the button into "Remove"; each "Remove" click lowers the badge by 1 down to no badge and turns the button back into "Add to cart" (TC-KAN-6-09 Expected, story KAN-6 AC1-AC3) / Actual: adding Backpack, Bike Light and Onesie works (badge 1, 2, 3), but clicking "Add to cart" on Bolt T-Shirt, Fleece Jacket and Test.allTheThings() T-Shirt (Red) does nothing (badge unchanged, button still "Add to cart"), so the badge ends at "3" instead of "6"; clicking "Remove" on Backpack, Bike Light and Onesie also does nothing (badge stays "3", buttons stay "Remove"); no alert, no message and no JS error: the clicks are silently ignored
- Suggested severity: Major
- Duplicate of: not checked (Jira tools unavailable)
- Status: FILED
- Jira: KAN-10
