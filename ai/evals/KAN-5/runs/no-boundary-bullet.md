# Test cases for KAN-5: Sort products by price

| ID | AC | Title | Preconditions | Steps | Data | Expected | Priority | Type | Automatable |
|----|----|-------|---------------|-------|------|----------|----------|------|-------------|
| TC-KAN-5-01 | AC1 | Sort by price low to high shows ascending prices | Logged in as standard_user, on /inventory.html | 1. Open the sort dropdown 2. Select "Price (low to high)" 3. Read the name and price of every product card top to bottom | Sort option: "Price (low to high)" | Dropdown shows "Price (low to high)"; URL still /inventory.html; exactly 6 products; prices in order $7.99, $9.99, $15.99, $15.99, $29.99, $49.99 (each price >= the previous); first product "Sauce Labs Onesie", last "Sauce Labs Fleece Jacket"; positions 3-4 are "Sauce Labs Bolt T-Shirt" and "Test.allTheThings() T-Shirt (Red)" in either order; each name still shows its own price (e.g. Onesie $7.99, Fleece Jacket $49.99) | High | Positive | Yes |
| TC-KAN-5-02 | AC2 | Sort by price high to low shows descending prices | Logged in as standard_user, on /inventory.html | 1. Open the sort dropdown 2. Select "Price (high to low)" 3. Read the name and price of every product card top to bottom | Sort option: "Price (high to low)" | Dropdown shows "Price (high to low)"; URL still /inventory.html; exactly 6 products; prices in order $49.99, $29.99, $15.99, $15.99, $9.99, $7.99 (each price <= the previous); first product "Sauce Labs Fleece Jacket", last "Sauce Labs Onesie"; positions 3-4 are "Sauce Labs Bolt T-Shirt" and "Test.allTheThings() T-Shirt (Red)" in either order; each name still shows its own price | High | Positive | Yes |
| TC-KAN-5-03 | AC1, AC2 | Switching between price sorts re-orders the list each time | Logged in as standard_user, on /inventory.html | 1. Select "Price (low to high)" 2. Read prices 3. Select "Price (high to low)" 4. Read prices 5. Select "Price (low to high)" again 6. Read prices | Sequence: low-high, high-low, low-high | After step 2: $7.99, $9.99, $15.99, $15.99, $29.99, $49.99; after step 4: exactly the reverse price sequence $49.99, $29.99, $15.99, $15.99, $9.99, $7.99; after step 6: ascending sequence again; product count is 6 after every step (no item lost or duplicated) | Medium | State | Yes |
| TC-KAN-5-04 | AC1, AC2 | Price sorting works for every non-locked user type | Logged in as the user in Data, on /inventory.html | 1. Select "Price (low to high)" 2. Read prices 3. Select "Price (high to low)" 4. Read prices | Users: problem_user; performance_glitch_user; error_user; visual_user (password secret_sauce) | For each user: after step 2 prices are $7.99, $9.99, $15.99, $15.99, $29.99, $49.99 and dropdown shows "Price (low to high)"; after step 4 prices are $49.99, $29.99, $15.99, $15.99, $9.99, $7.99 and dropdown shows "Price (high to low)"; no error message/alert is shown; 6 products listed | Medium | Negative | Yes |

## Coverage notes

- AC1 (ascending): TC-KAN-5-01, TC-KAN-5-03, TC-KAN-5-04 (3 cases).
- AC2 (descending): TC-KAN-5-02, TC-KAN-5-03, TC-KAN-5-04 (3 cases).
- Already automated: none (EVAL MODE, automation treated as absent).
- Boundary (equal prices) is covered inside TC-KAN-5-01/02: two products cost $15.99, so the check is
  "non-decreasing / non-increasing", and the story does not define a tie-break order, so either order of
  the two $15.99 items is accepted.
- Assumption: product catalogue and prices are the standard SauceDemo set (Onesie $7.99, Bike Light $9.99,
  Bolt T-Shirt $15.99, T-Shirt (Red) $15.99, Backpack $29.99, Fleece Jacket $49.99). The story itself does not
  list prices; if the catalogue changes, the exact price lists in Expected must be updated, but the ordering rule stays.
- Assumption: "products page" is /inventory.html after login. The AC does not restrict the user type, so
  TC-KAN-5-04 checks the same behaviour for the other loginable users. Those users are known to have
  deliberate glitches on SauceDemo, so failures there may be expected product bugs. It is typed Negative
  because these are the unusual accounts. locked_out_user is left out because it cannot reach the products page.
- Not covered (not in the story): the default sort order, name sorting, whether the chosen sort persists after a
  page refresh or after going to another page and coming back, and sorting while logged out (the products page
  needs a login, so the AC's precondition cannot be met).
