# Test cases for KAN-6: Cart badge reflects item count

| ID | AC | Title | Preconditions | Steps | Data | Expected | Priority | Type | Automatable |
|----|----|-------|---------------|-------|------|----------|----------|------|-------------|
| TC-KAN-6-01 | AC1 | No cart badge on products page with an empty cart | Fresh session, logged in as standard_user, cart empty | 1. Log in 2. Land on the products page (/inventory.html) 3. Inspect the cart icon | standard_user / secret_sauce | URL ends with /inventory.html; cart icon is visible; cart badge element is not present (0 badge elements) | High | Positive | Yes |
| TC-KAN-6-02 | AC2 | Badge shows N after adding N products | Logged in as standard_user, cart empty, on products page | 1. Click "Add to cart" on the first N products in the list 2. Read the cart badge text | Row a: N=1; Row b: N=3; Row c: N=6 (all products) | Badge is visible and its text is exactly "1" / "3" / "6" respectively; N buttons now read "Remove" | High | Positive | Yes |
| TC-KAN-6-03 | AC2 | Badge count persists across refresh and navigation | Logged in as standard_user, 2 products added from products page | 1. Note badge 2. Reload the page 3. Open a product detail page 4. Open the cart page 5. Click "Continue Shopping" | 2 products: Sauce Labs Backpack, Sauce Labs Bike Light | Badge text is "2" after each of steps 1-5; cart page lists exactly 2 items | Medium | State | Yes |
| TC-KAN-6-04 | AC3 | Removing one item decreases badge by 1 | Logged in as standard_user, 3 products in cart (badge "3") | 1. Remove one item from the location given in Data 2. Read the cart badge text | Row a: remove via "Remove" on products page; Row b: remove via "Remove" on cart page; Row c: remove via "Remove" on product detail page | Badge text changes from "3" to "2" in every row; removed product's button reads "Add to cart" again (rows a, c) / item no longer listed (row b) | High | Positive | Yes |
| TC-KAN-6-05 | AC3, AC1 | Removing the last item hides the badge | Logged in as standard_user, 1 product in cart (badge "1") | 1. Click "Remove" on that product on the products page 2. Inspect the cart icon | Sauce Labs Backpack | Cart badge element is not present (0 badge elements); no badge shows "0" | High | Boundary | Yes |
| TC-KAN-6-06 | AC2, AC3 | Badge tracks a mixed add/remove sequence | Logged in as standard_user, cart empty, on products page | 1. Add A and B 2. Remove A 3. Add C, D, E 4. Remove B | A=Sauce Labs Backpack, B=Sauce Labs Bike Light, C=Sauce Labs Bolt T-Shirt, D=Sauce Labs Fleece Jacket, E=Sauce Labs Onesie | Badge text after each step: "2", "1", "4", "3" | Medium | State | Yes |

## Coverage notes

- AC1: TC-KAN-6-01, TC-KAN-6-05 (2 cases)
- AC2: TC-KAN-6-02, TC-KAN-6-03, TC-KAN-6-06 (3 cases)
- AC3: TC-KAN-6-04, TC-KAN-6-05, TC-KAN-6-06 (3 cases)
- Already automated: none (EVAL MODE, treated as no existing automation).

Assumptions:
- "No cart badge is shown" (AC1) means the badge element is absent, not a badge showing "0"; TC-KAN-6-05 applies the same rule once the cart becomes empty again.
- N is bounded by the 6 products on SauceDemo, and each product can be added only once (the button toggles to "Remove"), so N=6 is the upper boundary and adding the same product twice is not a reachable negative path.
- The story does not specify where items are added or removed from; TC-KAN-6-04 covers all three Remove entry points (products page, cart page, product detail page) as data rows.
- Persistence across reload/navigation (TC-KAN-6-03) is read as implied by "the badge shows N" at any time the shopper looks; the story does not state it explicitly.
- Only standard_user is used; behaviour for other users (e.g. problem_user, error_user) is not specified by the story and is not covered.
