# Test cases for KAN-5: Sort products by price

| ID          | AC       | Title | Preconditions | Steps | Data | Expected | Priority | Type | Automatable |
|-------------|----------|-------|---------------|-------|------|----------|----------|------|-------------|
| TC-KAN-5-01 | AC1      | Sorting by price low to high orders products by ascending price | Logged in as standard_user, on products page (/inventory.html), default sort | 1. Open the sort dropdown 2. Select "Price (low to high)" 3. Read every product name and its price, top to bottom | standard_user / secret_sauce; option "Price (low to high)" | Exactly 6 products, each name shown once, in this order (name + price on the same item): 1 "Sauce Labs Onesie" $7.99; 2 "Sauce Labs Bike Light" $9.99; 3 and 4 "Sauce Labs Bolt T-Shirt" $15.99 and "Test.allTheThings() T-Shirt (Red)" $15.99, in either order; 5 "Sauce Labs Backpack" $29.99; 6 "Sauce Labs Fleece Jacket" $49.99 | High | Positive | Yes |
| TC-KAN-5-02 | AC2      | Sorting by price high to low orders products by descending price | Logged in as standard_user, on products page (/inventory.html), default sort | 1. Open the sort dropdown 2. Select "Price (high to low)" 3. Read every product name and its price, top to bottom | standard_user / secret_sauce; option "Price (high to low)" | Exactly 6 products, each name shown once, in this order (name + price on the same item): 1 "Sauce Labs Fleece Jacket" $49.99; 2 "Sauce Labs Backpack" $29.99; 3 and 4 "Sauce Labs Bolt T-Shirt" $15.99 and "Test.allTheThings() T-Shirt (Red)" $15.99, in either order; 5 "Sauce Labs Bike Light" $9.99; 6 "Sauce Labs Onesie" $7.99 | High | Positive | Yes |
| TC-KAN-5-04 | AC1, AC2 | Changing the price sort re-orders the list and the dropdown shows the active option | Logged in as standard_user, on products page | 1. Select "Price (low to high)" 2. Select "Price (high to low)" 3. Select "Price (low to high)" again 4. After each step read names, prices and the active sort label | standard_user / secret_sauce | After steps 1 and 3: names and prices exactly as in TC-KAN-5-01 Expected, active sort label reads "Price (low to high)"; after step 2: names and prices exactly as in TC-KAN-5-02 Expected, active sort label reads "Price (high to low)"; URL stays /inventory.html | Medium | State | Yes |
| TC-KAN-5-05 | AC1, AC2 | Price sort gives the correct order for every other shopper account | On login page | 1. Log in with the user from Data 2. Select "Price (low to high)" and read every product name and price 3. Select "Price (high to low)" and read every product name and price | One data row per account, password secret_sauce: Row 1 problem_user; Row 2 performance_glitch_user; Row 3 error_user; Row 4 visual_user | For every row: step 2 shows names and prices exactly as in TC-KAN-5-01 Expected; step 3 shows names and prices exactly as in TC-KAN-5-02 Expected; the active sort label matches the selected option after each step; no error dialog is shown | Medium | Positive | Yes |

## Coverage notes

**Cases per AC**
- AC1 (Price low to high): TC-KAN-5-01, TC-KAN-5-04, TC-KAN-5-05
- AC2 (Price high to low): TC-KAN-5-02, TC-KAN-5-04, TC-KAN-5-05

**Retired IDs**
- TC-KAN-5-03 is retired and must not be reused. Its only new check ("exactly 6 products, no name missing or duplicated, both $15.99 items at positions 3 and 4 in either order") is now fully included in the Expected of TC-KAN-5-01 and TC-KAN-5-02 (review Gap 4).

**Gate 1 decisions** (recorded verbatim)
1. Scope: ALL SauceDemo shopper accounts are in scope for "a shopper" (standard_user, problem_user, performance_glitch_user, error_user, visual_user). Where an account is expected to show wrong behaviour, keep the case as a normal pass/fail check with the CORRECT expected result: failures are to be treated as real product bugs for the defect-logger, not hidden.
2. Fix TC-KAN-5-05's Type (it is a Positive variation, not Negative).
3. Put the full expected product-name order (with prices) in TC-KAN-5-01 and TC-KAN-5-02, allowing the two $15.99 items in either order; then merge or drop TC-KAN-5-03 if it becomes redundant (keep its ID retired, do not reuse it for a different case).
4. Gaps 5 and 6 (state after navigating back; logged-out negative case) are OPTIONAL: add a case only if you judge it valuable, and say why in Coverage notes.

**How the review gaps were handled**
- Gap 2 (names not checked against prices): TC-KAN-5-01 and TC-KAN-5-02 now list the full name order with each item's price. TC-KAN-5-04 and TC-KAN-5-05 refer to those lists, so a bug that sorts prices but leaves names or rows in the wrong place fails every case.
- Gap 3 (TC-KAN-5-05): Type changed to Positive. Following gate 1 decision 1, the case is not split and no row is marked "known defect": all four accounts stay as plain pass/fail data rows with the correct expected result. Priority raised from Low to Medium because these accounts are now explicitly in scope. On the public site, problem_user, error_user and visual_user are likely to fail; per gate 1 these failures are product bugs for the Defect Logger.
- Gap 4 (TC-KAN-5-03 duplicate): dropped and its ID retired, see above.
- Gap 5 (state after navigating back), optional, not added: the story does not say whether the sort must survive leaving and returning to the products page, so any Expected would be an invented requirement (on SauceDemo the sort resets to "Name (A to Z)", which may or may not be intended). The "Remove buttons stay on the right products" idea belongs to the cart story. Recommend raising the persistence question with the product owner; if it becomes an AC, add a State case then.
- Gap 6 (logged-out negative case), optional, not added: blocking access to /inventory.html without login is a login/authentication rule, not part of either sort AC, and is better owned by the login story. There is still no Negative case for KAN-5: the sort control is a fixed dropdown with no invalid input to give.

**Already automated**
- TC-KAN-5-01: `InventoryTest.sortByPriceLowToHigh` (`@TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-01")`). ID and meaning unchanged; the Expected is now stricter (full name and price order).
- Note for the Automation Engineer (review Gap 1): the current test only checks that the price list it reads is non-decreasing, so it passes on an empty list, a single item or a wrong subset, and it checks no names. It should assert 6 products and the full name and price order from TC-KAN-5-01 Expected (allowing either order for the two $15.99 items).
- TC-KAN-5-02, TC-KAN-5-04, TC-KAN-5-05: not yet automated.

**Assumptions**
- "Products page" means /inventory.html after logging in. standard_user is the primary user; the other accounts are covered in TC-KAN-5-05 (gate 1 decision 1).
- Expected names and prices come from the current SauceDemo catalogue. If the catalogue changes, update the Expected columns; the ACs themselves only require ascending or descending price order.
- The story does not say how to order equal prices, so the two $15.99 items may appear in either order at positions 3 and 4.
- Not covered because the story does not mention them: sort after page refresh or navigation, sorting by name, and the default sort order.
