# Coverage review for KAN-6: Cart badge reflects item count

## Coverage matrix

| AC | Test cases | Proven? (yes/partly/no) | Automated today? |
|----|------------|-------------------------|------------------|
| AC1: empty cart, products page, no badge | TC-KAN-6-02, TC-KAN-6-07, TC-KAN-6-09, TC-KAN-6-10 | yes (02: fresh login from a new browser context; the badge element is absent, the cart link is visible, and all 6 cards read "Add to cart". 07 Row A/B and 10 step 6: the badge is absent again on `/inventory.html` after the last item is removed) | no (none of 02, 07, 09 or 10 is automated) |
| AC2: add N products, badge shows N | TC-KAN-6-01, TC-KAN-6-03, TC-KAN-6-04, TC-KAN-6-05, TC-KAN-6-08, TC-KAN-6-09, TC-KAN-6-10 | yes (03 checks every N from 1 to 6. 04 checks that the same product is counted once. 05 checks that the count survives the cart page, a reload and two ways back. 10 checks re-adding) | partly: only TC-KAN-6-01 (`InventoryTest.addTwoItemsUpdatesCartBadge`, N=2, standard_user). The boundaries, duplicate add, persistence, other users and the cycle are not automated |
| AC3: remove one, badge decreases by 1 | TC-KAN-6-06, TC-KAN-6-07, TC-KAN-6-08, TC-KAN-6-09, TC-KAN-6-10 | yes (06 goes from 3 to 2 from three places: products page, cart page and detail page, and checks which items are left. 07 goes 3, 2, 1, then no badge on two pages. 10 goes 2 to 1 twice inside a cycle) | no |

Traceability: the IDs run from TC-KAN-6-01 to TC-KAN-6-10, all follow `TC-KAN-6-NN`, and no ID is reused. TC-KAN-6-01 keeps its title and meaning, and it still matches `@TestCaseId(story = "KAN-6", testCase = "TC-KAN-6-01")` in `InventoryTest`. Only its precondition wording changed, and that does not change the test. TC-KAN-6-09 is a new ID, as Gate 1 decision 2 required.

Test data: all six products and all four users (standard_user, performance_glitch_user, visual_user, error_user, problem_user via `secret_sauce`) exist on SauceDemo and match `knowledge-base/`. locked_out_user is correctly excluded.

### Round 1 gaps: resolution check

| Round 1 gap | Status in round 2 |
|---|---|
| 1. No add / remove / re-add cycle | Resolved: TC-KAN-6-10 checks the exact badge after each of its 7 steps, including the absent badge and the add again from empty. |
| 2. 08 mixed expected-to-fail users with expected-to-pass users | Resolved, as Gate 1 decision 2 asked. 08 now has only performance_glitch_user and visual_user. 09 has error_user and problem_user, keeps the correct (not weakened) Expected and is labelled as a known-issue check for triage. |
| 3. The empty-cart precondition only mentioned cookies | Resolved: every case now starts with "New browser context (no cookies, no local storage)". 06 and 07 build their cart through the UI from that clean state. |
| 4. Logout and Reset App State not addressed | Resolved by scoping: both are listed under "Deliberately left out" as questions for the product owner. |
| 5. Removing on the cart page down to empty not checked | Resolved: TC-KAN-6-07 Row B ends with 0 line items and no badge, then checks AC1 on `/inventory.html`. |
| 6. Detail page add and remove | Partly resolved. Remove is covered (06 Row C). Add was explicitly left out, with a reason, as a product-owner question. See Gap 3. |
| 7. 06 Row A did not check that the other items stay | Resolved. |
| 8. 05 "navigate back" was ambiguous | Resolved, as Gate 1 decision 3 asked: Row A uses "Continue Shopping" and Row B uses browser Back once. |
| 9. 01 is a duplicate of 03 | Resolved: the overlap is recorded in the Coverage notes, and 01 is kept as the automated smoke check. |

## Gaps

None of these blocks approval. Every AC is proven and every Expected is exact. These gaps are left for the human to decide (see Round).

1. **In TC-KAN-6-09, one failed click makes every later badge value wrong, so the result cannot say exactly which clicks failed.** The Expected is a fixed list ("1".."6", then "5".."1", absent). If problem_user's add fails on product 3, the badge reads "2" there and every later step is off by one, so steps 4 to 12 also fail. The case says it is meant to show exactly which product clicks fail, but with fixed values that is unclear. The per-card button check ("Remove" / "Add to cart") still points to the product, but only if the automation uses soft assertions and does not stop at the first failure. Suggest:
   - state the per-click check as "badge equals the previous value +1 (or -1), and the clicked card's button text flips";
   - keep the absolute checks only for the end states: "6" after all adds, absent after all removes;
   - note in the case that the automation must use soft assertions (as `InventoryTest`'s KAN-5 sort test already does), so all 12 clicks are recorded.

   The expectations do not get weaker, because the final values stay absolute.
2. **TC-KAN-6-09's Expected column contains an instruction: "Record per row which product clicks failed and any alert text."** This is a reporting step, not a pass/fail check. Suggest: move it to Steps (e.g. "3. Record failed clicks and dialog messages per row") or to Coverage notes, so the Expected column holds only checkable results.
3. **AC2 has no case that adds from the product detail page.** AC3 has one (06 Row C), and the designer used the "any entry point" reading for AC3. The designer listed this as a product-owner question, which is acceptable. The risk is still real, because the detail page has its own button and its own state. Suggest, if the human wants it: a Row C on TC-KAN-6-04: open "Sauce Labs Fleece Jacket", click "Add to cart", badge "1", detail button reads "Remove". Then "Back to products": the Fleece Jacket card reads "Remove" and the badge is "1". This also tests the duplicate-add rule across pages.
4. **TC-KAN-6-04 does not really try to add the same product twice.** It only checks that the button changes to "Remove", so it is closer to a Positive check than to a Negative one. Suggest adding a data row that double-clicks "Add to cart" quickly on the Onesie. The expected result is then exactly one of two outcomes: badge "1" with the card reading "Remove", or no badge with the card reading "Add to cart". The badge must never read "2". A double-fire bug in the counter would only show up this way.
5. **TC-KAN-6-08 and TC-KAN-6-09 do not check AC1 for their users before step 1.** Their preconditions put the user on `/inventory.html` but never check that the badge is absent there first. Suggest adding "badge not present before step 1" to both Expected columns. This costs almost nothing and gives AC1 a check for the special users.
6. **Minor wording.** TC-KAN-6-08's title "Badge count for other users expected to behave correctly" is vague; suggest "Badge counts add and remove for performance_glitch_user and visual_user". TC-KAN-6-06 Row B says "open `/cart.html`"; name the action ("click the cart link"), as 05 does, so the automation does not mix `page.goto` and a click.

Informational (automation status, not a defect): only AC2 has any automation, and only at N=2 for standard_user (TC-KAN-6-01). AC1 and AC3 are covered only by cases that are not automated yet. 06 Row C and 07 Row B also need the product detail page and the "Continue Shopping" / "Back to products" buttons in page objects first (knowledge base: "Not modelled yet").

## Score

9/10: every AC is proven by exact, observable Expected results, all round 1 gaps and Gate 1 decisions are handled, and only minor problems remain (09 has fixed values that cascade after one failure and an instruction inside its Expected; there is no detail-page add for AC2).

## Round

Round 2 of 2. Escalate to human: Gaps 1 to 6 are minor and do not block approval. The human should decide whether to fix them before automation, or to note them for the Automation Engineer (soft assertions and the relative per-click checks in 09).

VERDICT: APPROVED
