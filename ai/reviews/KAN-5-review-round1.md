# Review of KAN-5: Sort products by price

Reviewed: `ai/testcases/KAN-5.md` against `ai/stories/KAN-5.json` and `src/test/java` (`@TestCaseId(story = "KAN-5"`).

## Coverage matrix

| AC | Test cases | Proven? (yes/partly/no) | Automated today? |
|----|------------|-------------------------|------------------|
| AC1: sort "Price (low to high)" shows ascending price order | TC-KAN-5-01 (main), TC-KAN-5-03, TC-KAN-5-04, TC-KAN-5-05 | yes. TC-KAN-5-01 gives the exact 6-price ascending list. | Partly. TC-KAN-5-01 is automated as `InventoryTest.sortByPriceLowToHigh`, but it only checks that the list it reads is non-decreasing. It does not check the count, the exact prices or any names (see Gap 1). |
| AC2: sort "Price (high to low)" shows descending price order | TC-KAN-5-02 (main), TC-KAN-5-03, TC-KAN-5-04, TC-KAN-5-05 | yes. TC-KAN-5-02 gives the exact 6-price descending list. | No. TC-KAN-5-02 to TC-KAN-5-05 are not automated. |

Test data check: standard_user, problem_user, performance_glitch_user, error_user and visual_user are real SauceDemo accounts with password secret_sauce. The catalogue prices and names in Expected match SauceDemo: Onesie $7.99, Bike Light $9.99, Bolt T-Shirt $15.99, Test.allTheThings() T-Shirt (Red) $15.99, Backpack $29.99, Fleece Jacket $49.99. The two dropdown option labels are correct.

Traceability check: all IDs follow `TC-KAN-5-NN`. TC-KAN-5-01 still has the same ID and meaning as the automated `@TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-01")`.

## Gaps

1. **The automated TC-KAN-5-01 is much weaker than its Expected (automation risk, not a design defect).** `sortByPriceLowToHigh` sorts a copy of what it read and compares. If `prices()` returns an empty list, a single item or a wrong subset, the test still passes. It does not assert "6 products", the exact price list or the first and last names. So AC1 only looks automated. Suggestion for the Automation Engineer: assert the full expected list `[7.99, 9.99, 15.99, 15.99, 29.99, 49.99]`, or at least `size() == 6` plus the order check, and assert the first and last product names as TC-KAN-5-01 says.

2. **Names are not checked against prices, apart from the first and last item.** TC-KAN-5-01 and TC-KAN-5-02 check the price column and only two names. Suppose a bug sorts the price labels but leaves names in the old order, or swaps descriptions or images, as problem_user does on the public site. Positions 2 to 5 would still pass. That bug matters to a shopper looking for "affordable items". Suggestion: in TC-KAN-5-01 and TC-KAN-5-02, list the full expected name order with each price, for example `Onesie $7.99, Bike Light $9.99, {Bolt T-Shirt | T-Shirt (Red)} $15.99 (either order), Backpack $29.99, Fleece Jacket $49.99`, and the reverse for high to low.

3. **TC-KAN-5-05 has the wrong Type and an Expected that is likely to fail.** Logging in as other valid accounts and sorting is a Positive variation, not a Negative case. "Negative" here misreports the negative coverage, which is actually zero. The designer already notes that problem_user and error_user are known to break sorting on the public site. visual_user is also known to show visual and price glitches on the inventory page, so the exact-price Expected may fail for reasons outside this story. Suggestion: set Type to Positive. Then split the case so that performance_glitch_user stays as a regression row, and problem_user, error_user and visual_user are either removed or marked "known defect, expected to fail" after the human decision at gate 1. A row that we expect to fail should not stay in the regression suite as a plain pass/fail check.

4. **TC-KAN-5-03 largely repeats TC-KAN-5-01 and TC-KAN-5-02.** Those two already require exactly 6 products and put $15.99 at positions 3 and 4. The only new risk TC-KAN-5-03 covers is "no name lost or duplicated". Suggestion: if Gap 2 is fixed with full name lists in TC-KAN-5-01 and TC-KAN-5-02, merge or drop TC-KAN-5-03. Otherwise keep it, but cut its Expected down to the name-set check so it does not repeat the other cases.

5. **No state cases beyond switching the dropdown (minor; ask the product owner).** The Given is "I am on the products page". It is undefined what a shopper sees when they come back to that page after opening a product detail page, after the cart, or after a refresh. On SauceDemo the sort resets to Name (A to Z). The designer excluded this on purpose, which is defensible, but the question should go to the product owner and not be assumed away. Suggestion: raise it at gate 1. If it is in scope, add a State case: sort low to high, open "Sauce Labs Onesie", click "Back to products", then assert the expected active sort label and price order. Also consider one State case that sorts with items already in the cart and asserts that the "Remove" buttons stay on the right products after the reorder. This catches the risk of reordering mismatched rows.

6. **No real Negative case exists (information).** The control is a fixed `<select>`, so the designer is right that there is no free-text invalid input. Not all Negative risk is covered, though. Suggestion, optional: add a Negative case asserting that the products page redirects to login with an error when opened directly without logging in, so sorting cannot be reached. Only add it if the team counts this as part of this story. It is more likely covered elsewhere.

## Score

8/10. Both ACs are proven by exact, checkable price lists with correct SauceDemo data. The weaknesses are partial name checking, a mislabelled and fragile TC-KAN-5-05, and one largely duplicate case. The single existing automated test for AC1 is too weak to count as real coverage.

## Round

Round 1 of 2

VERDICT: APPROVED
