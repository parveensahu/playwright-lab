# Review of KAN-5: Sort products by price (round 2)

Reviewed: the revised `ai/testcases/KAN-5.md` against `ai/stories/KAN-5.json`, the round 1 review (`ai/reviews/KAN-5-review-round1.md`) and `src/test/java` (`@TestCaseId(story = "KAN-5"`). I treated the Gate 1 decisions in the Coverage notes as requirements: all five shopper accounts are in scope, and expected failures count as product bugs.

## Coverage matrix

| AC | Test cases | Proven? (yes/partly/no) | Automated today? |
|----|------------|-------------------------|------------------|
| AC1: "Price (low to high)" shows ascending price order | TC-KAN-5-01 (main), TC-KAN-5-04, TC-KAN-5-05 | yes. TC-KAN-5-01 gives the exact order of all 6 items, each name with its price, and allows the two $15.99 items in either order. TC-KAN-5-05 runs the same check for the other 4 accounts. | Partly. Only TC-KAN-5-01 is automated (`InventoryTest.sortByPriceLowToHigh`). It still only checks that the prices it reads never go down. It does not check the count or any names, so it does not prove the revised Expected (see Gap 1). |
| AC2: "Price (high to low)" shows descending price order | TC-KAN-5-02 (main), TC-KAN-5-04, TC-KAN-5-05 | yes. TC-KAN-5-02 gives the exact reverse order of all 6 items, each name with its price. | No. TC-KAN-5-02, TC-KAN-5-04 and TC-KAN-5-05 are not automated. |

**Round 1 gaps: were they resolved?**

| Round 1 gap | Status |
|----|----|
| 1. The automated TC-KAN-5-01 is weaker than its Expected | Not resolved. The designer added a note for the Automation Engineer, but the Java code has not changed. Now that the Expected is stricter, the difference is bigger (see Gap 1 below). |
| 2. Names not checked against prices | Resolved. TC-KAN-5-01 and TC-KAN-5-02 list all 6 names with their prices. TC-KAN-5-04 and TC-KAN-5-05 refer to those lists. |
| 3. TC-KAN-5-05 has the wrong Type and a fragile Expected | Resolved under Gate 1. Type is now Positive. All rows stay as plain pass/fail checks with the correct expected result, as the human decided. |
| 4. TC-KAN-5-03 duplicates other cases | Resolved. The case is dropped, its ID is retired and not reused, and its check is merged into TC-KAN-5-01 and TC-KAN-5-02. |
| 5. Sort state after navigating away and back | Not added. This was optional at Gate 1, and the designer explains why. The question for the product owner is still open (see Gap 3). |
| 6. No Negative case | Not added. This was optional at Gate 1, and the designer explains why. I accept this: a fixed dropdown has no invalid input, and the logged-out access check belongs to the login story. |

Test data check: standard_user, problem_user, performance_glitch_user, error_user and visual_user are real SauceDemo accounts with password secret_sauce. All 6 names and prices match the current SauceDemo catalogue. The option labels "Price (low to high)" and "Price (high to low)" are correct.

Traceability check: all IDs follow `TC-KAN-5-NN`. TC-KAN-5-01 has the same ID and meaning as the automated `@TestCaseId(story = "KAN-5", testCase = "TC-KAN-5-01")`; only its Expected got stricter. TC-KAN-5-03 is retired, so the missing number is on purpose.

## Gaps

1. **The automated TC-KAN-5-01 still does not prove its Expected, so the results will report AC1 as covered when it is not (automation risk, not a design defect).** `sortByPriceLowToHigh` copies the price list it read, sorts the copy and compares the two. It passes if the list is empty, has one item or is a wrong subset. It checks no names, so a bug that puts the wrong name next to a price still passes. `results.json` will show "TC-KAN-5-01 PASSED", and the Jira Reporter will treat that as proof of an Expected the test never checks. Suggestion for the Automation Engineer: assert that there are 6 items, then assert the full list of name and price pairs from TC-KAN-5-01, accepting either order at positions 3 and 4. Until then, count AC1 as not automated. **This needs a human decision:** the designer cannot fix it in a test design file.

2. **Some Expected checks in TC-KAN-5-05 are easy to automate wrongly (note for automation, checkable as written).**
   - "No error dialog is shown": on SauceDemo, error_user gets a native JavaScript `alert()` when it sorts. Playwright closes dialogs automatically unless the test listens for them, so a careless test would never see the alert and would pass the check. The automated test must listen for `page.onDialog` and fail if any dialog appears.
   - performance_glitch_user logs in slowly. A timeout there is likely to be classified as ENVIRONMENT or FLAKY, not as a sort bug. The automation should use a longer login timeout for that row so a timeout is not mistaken for a sort failure.
   - Each row has two checks, low to high and high to low. If a hard assertion fails in step 2, step 3 never runs. Suggestion: use soft assertions, or report each sort direction separately, so a failure in one direction does not hide the result of the other for problem_user, error_user and visual_user.

3. **The question about sort state after leaving the page is still with the product owner (round 1 Gap 5).** The designer was right not to make up an Expected. But neither the story nor Gate 1 recorded an answer: on SauceDemo the sort resets to "Name (A to Z)" when you come back to the products page. **Escalate to the product owner.** If they say the sort should persist, add a State case: sort low to high, open "Sauce Labs Onesie", click "Back to products", then check the active label and the order.

4. **The starting sort is not stated exactly (minor).** TC-KAN-5-01 and TC-KAN-5-02 say "default sort", and TC-KAN-5-04 does not give a starting sort at all. Suggestion: state the precondition as "active sort label reads 'Name (A to Z)'". That proves step 2 really changed the sort and that the list was not already in that order.

5. **No case covers sorting when several products have the same price, beyond the one pair the catalogue already has (information).** The only tie is the two $15.99 items, and allowing either order is right because the story says nothing about ties. No change is needed. If the product owner wants a fixed tie-break (for example by name), it should become an AC first.

## Score

9/10. Both ACs are proven by exact, checkable lists of names and prices, with correct SauceDemo data, and every round 1 design gap is fixed or reasonably declined. The remaining risk is that the one automated test is too weak and still reports AC1 as covered, which the designer cannot fix.

## Round

Round 2 of 2

The test design meets the bar: every AC is proven and every Expected can be checked. Two items remain that the designer cannot close: Gap 1 (the automated test does not check its Expected; this belongs to the Automation Engineer) and Gap 3 (whether the sort should persist after leaving the page; this is a product owner question). Escalate to human.

VERDICT: APPROVED
