# Defects for KAN-5

Source run: ai/runs/2026-11-29/results.json (Full Suite, chromium, https://www.saucedemo.com). 6 KAN-5 failures, all in TC-KAN-5-05 (`InventoryTest.priceSortIsCorrectForOtherShoppers`). Each was rerun once with `mvn -q test -Dtest=InventoryTest#priceSortIsCorrectForOtherShoppers`: all 6 failed again in the same way, and both performance_glitch_user rows passed again.

| Defect | Classification | Rows |
|--------|----------------|------|
| TC-KAN-5-05 [problem_user] Price sort does nothing: list and label stay on "Name (A to Z)" | PRODUCT_BUG | problem_user, low to high; problem_user, high to low |
| TC-KAN-5-05 [error_user] Price sort shows "Sorting is broken!" alert and list stays on "Name (A to Z)" | PRODUCT_BUG | error_user, low to high; error_user, high to low |
| TC-KAN-5-05 [visual_user] Product list shows wrong, random prices, so price-sorted list is not in price order | PRODUCT_BUG | visual_user, low to high; visual_user, high to low |

Note for the pipeline (not a product defect): `ResultsJsonListener.shorten()` (src/test/java/com/learn/qa/listeners/ResultsJsonListener.java, lines 118-123) cuts the error at the first "\nCall log:". When a Playwright soft assertion fails first, every later soft-assert message is dropped from results.json. Because of this, the problem_user and error_user rows showed only the label failure. The full messages (wrong order, alert dialog) are in target/surefire-reports/com.learn.qa.InventoryTest.txt. Suggested fix: remove only the Call log block, not everything after it.

## TC-KAN-5-05 [problem_user] Price sort does nothing: list and sort label stay on "Name (A to Z)"

- Classification: PRODUCT_BUG
- Rows: problem_user, low to high; problem_user, high to low
- Evidence: screenshot target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-problem_user__low_to_high-1795974302940.png, screenshot target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-problem_user__high_to_low-1795974300817.png, trace target/traces/InventoryTest.priceSortIsCorrectForOtherShoppers-problem_user__low_to_high-1795974302940.zip, trace target/traces/InventoryTest.priceSortIsCorrectForOtherShoppers-problem_user__high_to_low-1795974300817.zip (no dialog or console error in either trace); rerun evidence target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-problem_user__low_to_high-1795974553677.png, target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-problem_user__high_to_low-1795974552525.png
- Rerun result: failed again
- Steps to reproduce: 1. Open https://www.saucedemo.com 2. Log in as problem_user / secret_sauce 3. On the Products page open the sort dropdown and choose "Price (low to high)" 4. Note the sort label and the product order 5. Choose "Price (high to low)" and note them again
- Expected / Actual: Expected after "Price (low to high)": Onesie $7.99, Bike Light $9.99, Bolt T-Shirt / Test.allTheThings() T-Shirt (Red) $15.99, Backpack $29.99, Fleece Jacket $49.99, with the label "Price (low to high)"; after "Price (high to low)" the reverse order, with the label "Price (high to low)" (TC-KAN-5-01/02 Expected) / Actual in both directions: the label stays "Name (A to Z)" and the list stays in name order (Backpack $29.99, Bike Light $9.99, Bolt T-Shirt $15.99, Fleece Jacket $49.99, Onesie $7.99, Test.allTheThings() T-Shirt (Red) $15.99); the selection is ignored and no error is shown
- Suggested severity: Major
- Duplicate of: not checked (Jira tools unavailable)
- Status: FILED
- Jira: KAN-8

## TC-KAN-5-05 [error_user] Price sort fails with "Sorting is broken!" alert and list stays on "Name (A to Z)"

- Classification: PRODUCT_BUG
- Rows: error_user, low to high; error_user, high to low
- Evidence: screenshot target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-error_user__low_to_high-1795974300487.png, screenshot target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-error_user__high_to_low-1795974299478.png, trace target/traces/InventoryTest.priceSortIsCorrectForOtherShoppers-error_user__low_to_high-1795974300487.zip, trace target/traces/InventoryTest.priceSortIsCorrectForOtherShoppers-error_user__high_to_low-1795974299478.zip (both traces have a BrowserContext dialog event: type alert, message "Sorting is broken! This error has been reported to Backtrace."); rerun evidence target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-error_user__low_to_high-1795974552261.png, target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-error_user__high_to_low-1795974552558.png
- Rerun result: failed again
- Steps to reproduce: 1. Open https://www.saucedemo.com 2. Log in as error_user / secret_sauce 3. On the Products page open the sort dropdown and choose "Price (low to high)" 4. Note the browser alert, dismiss it, then note the sort label and product order 5. Choose "Price (high to low)" and note the same again
- Expected / Actual: Expected no error dialog, and the products in ascending (low to high) or descending (high to low) price order, with the matching sort label (TC-KAN-5-01/02/05 Expected) / Actual in both directions: an alert "Sorting is broken! This error has been reported to Backtrace." appears, then the label stays "Name (A to Z)" and the list stays in name order (first item Sauce Labs Backpack $29.99)
- Suggested severity: Major
- Duplicate of: not checked (Jira tools unavailable)
- Status: DRAFT (awaiting human approval)

## TC-KAN-5-05 [visual_user] Product list shows wrong, random prices, so price-sorted list is not in price order

- Classification: PRODUCT_BUG
- Rows: visual_user, low to high; visual_user, high to low
- Evidence: screenshot target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-visual_user__high_to_low-1795974298314.png, screenshot target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-visual_user__low_to_high-1795974294580.png, trace target/traces/InventoryTest.priceSortIsCorrectForOtherShoppers-visual_user__high_to_low-1795974298314.zip, trace target/traces/InventoryTest.priceSortIsCorrectForOtherShoppers-visual_user__low_to_high-1795974294580.zip; rerun evidence target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-visual_user__high_to_low-1795974547987.png, target/screenshots/InventoryTest.priceSortIsCorrectForOtherShoppers-visual_user__low_to_high-1795974548490.png
- Rerun result: failed again (same symptom, different wrong prices: Fleece Jacket $72.19 then $26.52, Onesie $52.39 then $78.16)
- Steps to reproduce: 1. Open https://www.saucedemo.com 2. Log in as visual_user / secret_sauce 3. On the Products page choose "Price (high to low)" 4. Read the price on each card top to bottom 5. Reload the page, choose "Price (low to high)" and read the prices again
- Expected / Actual: Expected each product shows its catalogue price (Fleece Jacket $49.99, Backpack $29.99, Bolt T-Shirt $15.99, Test.allTheThings() T-Shirt (Red) $15.99, Bike Light $9.99, Onesie $7.99) and the shown prices are in descending (or ascending) order (TC-KAN-5-01/02 Expected) / Actual: the sort label is correct and the product names are in the right order for the real prices, but each card shows a different, seemingly random price that changes between page loads (e.g. high to low shows $72.19, $44, $85.65, $97.26, $60.04, $90.31), so the list the shopper sees is not in price order and shows wrong prices
- Suggested severity: Critical
- Duplicate of: not checked (Jira tools unavailable)
- Status: DRAFT (awaiting human approval)
