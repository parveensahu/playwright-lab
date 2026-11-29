# Test cases for KAN-6: Cart badge reflects item count

| ID | AC | Title | Preconditions | Steps | Data | Expected | Priority | Type | Automatable |
|----|----|-------|---------------|-------|------|----------|----------|------|-------------|
| TC-KAN-6-01 | AC1 | No badge on products page with an empty cart | Fresh browser session (no stored cart); logged out | 1. Open https://www.saucedemo.com 2. Log in 3. Land on products page 4. Look at the cart icon (top right) | standard_user / secret_sauce | URL ends with `/inventory.html`; cart icon is visible; no cart badge element (`[data-test="shopping-cart-badge"]`) exists, i.e. count of badge elements = 0 | High | Positive | Yes |
| TC-KAN-6-02 | AC2 | Badge shows N after adding N products | Logged in as standard_user, empty cart, on products page | 1. Click "Add to cart" on the first N products in the list 2. Look at the cart icon | N=1: Sauce Labs Backpack; N=2: Backpack, Bike Light; N=6: all 6 products | Badge is visible and its text equals N ("1", "2", "6" respectively) | High | Boundary | Yes |
| TC-KAN-6-03 | AC2 | Badge count is kept across pages and refresh | Logged in as standard_user, empty cart | 1. On products page add Sauce Labs Backpack, Sauce Labs Bike Light, Sauce Labs Onesie 2. Open the Sauce Labs Fleece Jacket detail page 3. Open the cart page 4. Reload the cart page 5. Click "Continue Shopping" | 3 items | Badge text is "3" after step 1, on the detail page (step 2), on the cart page `/cart.html` (step 3), after reload (step 4) and back on `/inventory.html` (step 5) | Medium | State | Yes |
| TC-KAN-6-04 | AC3 | Removing one item on the products page decreases badge by 1 | Logged in as standard_user; Backpack, Bike Light, Onesie in cart (badge "3"); on products page | 1. Click "Remove" on Sauce Labs Bike Light 2. Look at the cart icon | Start count 3 | Badge text changes from "3" to "2"; Bike Light button text changes back to "Add to cart" | High | Positive | Yes |
| TC-KAN-6-05 | AC3 | Removing one item from the cart page or product detail page decreases badge by 1 | Logged in as standard_user; Backpack, Bike Light, Onesie in cart (badge "3") | 1. Go to the removal location in Data 2. Click "Remove" for Sauce Labs Backpack 3. Look at the cart icon | Row A: cart page `/cart.html`; Row B: Sauce Labs Backpack detail page | Badge text is "2"; Row A: cart page lists exactly 2 items (Bike Light, Onesie) | Medium | Positive | Yes |
| TC-KAN-6-06 | AC3, AC1 | Removing items one by one decrements to zero and badge disappears | Logged in as standard_user; Backpack, Bike Light, Onesie in cart (badge "3"); on products page | 1. Click "Remove" on Backpack 2. Check badge 3. Click "Remove" on Bike Light 4. Check badge 5. Click "Remove" on Onesie 6. Check cart icon 7. Reload products page | Start count 3 | After step 1 badge = "2"; after step 3 badge = "1"; after step 5 and after reload (step 7) no badge element exists (count = 0), no "0" badge is shown | High | Boundary | Yes |

## Coverage notes

- AC1: TC-KAN-6-01 (fresh empty cart), TC-KAN-6-06 (cart emptied by removal, then products page shows no badge). 2 cases.
- AC2: TC-KAN-6-02 (N = 1, 2, 6: minimum, typical, maximum product count), TC-KAN-6-03 (count holds across navigation and refresh). 2 cases.
- AC3: TC-KAN-6-04 (remove on products page), TC-KAN-6-05 (remove on cart page / detail page), TC-KAN-6-06 (repeated decrement down to the 1 -> 0 boundary). 3 cases.
- Already automated: none (eval mode, treated as no existing automation).

Assumptions:
- "No cart badge is shown" is interpreted as the badge element being absent (not a badge showing "0"). TC-01 and TC-06 check both.
- "Products page" is `/inventory.html`. AC2 does not say where products are added; the products page is used, and the cart badge is checked on other pages in TC-03 as an assumed consequence of "when I look at the cart icon" (the icon is in the header on every page).
- AC3 does not say where the item is removed; products page, cart page and product detail page all offer "Remove", so all three are covered (TC-04, TC-05).
- The story defines no invalid input, so there is no classic negative case. Each product's "Add to cart" button turns into "Remove", so the same product cannot be added twice from the UI; this is site behaviour, not a story requirement, and is not tested separately.
- Only standard_user is used. Behaviour for problem_user / error_user, and whether the cart survives logout/login, are not specified in the story and are out of scope.
