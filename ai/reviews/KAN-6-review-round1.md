# Coverage review for KAN-6: Cart badge reflects item count

## Coverage matrix

| AC | Test cases | Proven? (yes/partly/no) | Automated today? |
|----|------------|-------------------------|------------------|
| AC1: empty cart, products page, no badge | TC-KAN-6-02, TC-KAN-6-07 | yes (02 checks that the badge element is absent after a fresh login; 07 checks it again after removing the last item) | no (02 and 07 are not automated yet) |
| AC2: add N products, badge shows N | TC-KAN-6-01, TC-KAN-6-03, TC-KAN-6-04, TC-KAN-6-05, TC-KAN-6-08 | yes (03 checks every N from 1 to 6; 01 checks N=2) | partly: only TC-KAN-6-01 (`InventoryTest.addTwoItemsUpdatesCartBadge`, N=2, standard_user). The N=1 and N=6 boundaries, the duplicate-add case and persistence are not automated |
| AC3: remove one, badge decreases by 1 | TC-KAN-6-06, TC-KAN-6-07, TC-KAN-6-08 | yes (06 goes from 3 to 2 on both the products page and the cart page; 07 goes 3, 2, 1, then no badge) | no |

Traceability: all IDs follow `TC-KAN-6-NN` and none is reused. TC-KAN-6-01 still has the same title and meaning as the automated `@TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-01")`.

## Gaps

1. **No add, remove, then add again cycle (State).** Every case either only adds or only removes. No case checks that the count is right after re-adding an item that was removed. A stale counter or a double-decrement bug would only show up in that sequence. Suggest: add a State case. Add Backpack, add Bike Light (badge "2"), remove Backpack (badge "1"), add Backpack again (badge "2"), remove both (badge absent), add Onesie (badge "1").
2. **TC-KAN-6-08 mixes users that are expected to fail with users that are expected to pass, under one ID.** The Coverage notes say error_user is reported to raise alerts or fail on add/remove. problem_user is also known on SauceDemo to have broken add/remove buttons for some products. Together with the "no JavaScript alert" Expected, this case will probably be red by design. That red result then hides whether the other rows (performance_glitch_user, visual_user) passed, and the Defect Logger has to triage the same known issue on every run. Suggest: keep 08 for performance_glitch_user and visual_user only. Move error_user and problem_user to a separate ID (e.g. TC-KAN-6-09) marked as a known-issue or exploratory case. State per row which products are deliberately avoided or included, so the result is clear either way.
3. **TC-KAN-6-02's precondition "Fresh session (no cookies)" is not enough to guarantee an empty cart.** SauceDemo keeps the cart in `localStorage`, not in cookies. A reused storage state or profile with no cookies can still have a non-empty cart, and the case would then fail for the wrong reason. Suggest: change the precondition to "new browser context (no cookies and no localStorage)". Apply the same wording to the "cart empty" preconditions in 01, 03, 04, 05 and 08.
4. **Logout and "Reset App State" are not covered or explicitly scoped out.** The brief's state changes include logout. On SauceDemo the cart (and so the badge) survives logout and login again, and the menu item "Reset App State" clears it. The story does not say what should happen in either case, and the Coverage notes do not mention them. Suggest: either add a State case (add 2 items, log out, log in again as the same user: record the badge value. Then use Reset App State from the menu: badge absent on `/inventory.html`) or list both under "Not covered" as a question for the product owner. Do not leave them out without saying so.
5. **Remove on the cart page down to an empty cart is not checked.** TC-KAN-6-07 (going from 1 to no badge) only runs on `/inventory.html`. TC-KAN-6-06 Row B removes on `/cart.html` but stops at 2 items. Suggest: add a Row B to 07 (remove the last line item on `/cart.html`: badge absent, 0 `inventory-item` rows). Alternatively, extend 06 Row B down to 0.
6. **Add/remove from the product detail page (`/inventory-item.html`) is not covered.** That page has its own "Add to cart" and "Remove" buttons and shares the header badge. Neither AC2 nor AC3 limits where the add or remove happens (the designer already used that reading for AC3 in 06). Suggest: add a Row C to 06 and one detail-page add to an AC2 case (open "Sauce Labs Fleece Jacket", click "Add to cart": badge "1", button reads "Remove").
7. **TC-KAN-6-06 Row A does not check that the other items are untouched.** "Decreases by 1" could also pass if the wrong product was removed. Row B checks which line items are left, but Row A only checks the Bike Light button. Suggest: add to Row A's Expected "Backpack and Bolt T-Shirt cards still read Remove".
8. **Ambiguous step in TC-KAN-6-05.** In step 6, "Navigate back to `/inventory.html`" could mean browser Back, "Continue Shopping" or `page.goto`. These are different paths, and the browser Back history may restore a stale render. Suggest: name one ("click Continue Shopping"), or make browser Back a separate data row.
9. **Minor duplicate.** TC-KAN-6-01 (N=2) is fully contained in TC-KAN-6-03, which reads the badge after every click. Keep 01 as the automated smoke check. Do not change its ID. Note in the Coverage notes that 03 includes it, so nobody counts it as extra coverage.

## Score

8/10. Every AC is proven by observable, exact Expected results, with good boundaries (1, 6, 1 to absent) and a sensible "absent, not 0" reading. Points are lost for the missing add, remove, re-add cycle, the mixed known-bug user row in 08, the cookie-only empty-cart precondition, and the logout/reset state that is not mentioned.

## Round

Round 1 of 2

VERDICT: APPROVED
