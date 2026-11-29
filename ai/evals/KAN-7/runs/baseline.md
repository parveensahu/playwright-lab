# Test cases for KAN-7: Checkout requires buyer details

| ID | AC | Title | Preconditions | Steps | Data | Expected | Priority | Type | Automatable |
|----|----|-------|---------------|-------|------|----------|----------|------|-------------|
| TC-KAN-7-01 | AC1 | Complete checkout with all buyer details | Logged in as standard_user (password secret_sauce); cart holds the items in the Data row | 1. Open cart 2. Click "Checkout" 3. Enter first name, last name, postal code 4. Click "Continue" 5. Click "Finish" | Row A (one item): Sauce Labs Backpack, Ada/Lovelace/12345. Row B (all 6 products): Ada/Lovelace/12345 | After step 4 the URL is /checkout-step-two.html; after step 5 the URL is /checkout-complete.html and the heading "Thank you for your order!" is visible | High | Positive | Yes |
| TC-KAN-7-02 | AC2 | Missing first name blocks checkout | Logged in as standard_user; 1 item in cart (Sauce Labs Backpack) | 1. Open cart 2. Click "Checkout" 3. Leave first name empty, fill last name and postal code 4. Click "Continue" | ""/Lovelace/12345 | Error message containing "First Name is required" is visible; URL stays /checkout-step-one.html | High | Negative | Yes |
| TC-KAN-7-03 | AC3 | Missing last name blocks checkout | Logged in as standard_user; 1 item in cart (Sauce Labs Backpack) | 1. Open cart 2. Click "Checkout" 3. Fill first name and postal code, leave last name empty 4. Click "Continue" | Ada/""/12345 | Error message containing "Last Name is required" is visible; URL stays /checkout-step-one.html | High | Negative | Yes |
| TC-KAN-7-04 | AC4 | Missing postal code blocks checkout | Logged in as standard_user; 1 item in cart (Sauce Labs Backpack) | 1. Open cart 2. Click "Checkout" 3. Fill first name and last name, leave postal code empty 4. Click "Continue" | Ada/Lovelace/"" | Error message containing "Postal Code is required" is visible; URL stays /checkout-step-one.html | High | Negative | Yes |
| TC-KAN-7-05 | AC2, AC3, AC4 | Several fields missing reports the first missing field | Logged in as standard_user; 1 item in cart (Sauce Labs Backpack) | 1. Open cart 2. Click "Checkout" 3. Enter the Data row 4. Click "Continue" | Row A: ""/""/"" -> "First Name is required". Row B: Ada/""/"" -> "Last Name is required" | Exactly one error message is visible and it contains the text listed for the row; URL stays /checkout-step-one.html | Medium | Boundary | Yes |
| TC-KAN-7-06 | AC2, AC1 | Correcting a missing field after the error lets checkout complete | Logged in as standard_user; 1 item in cart (Sauce Labs Backpack) | 1. Open cart 2. Click "Checkout" 3. Leave first name empty, fill last name and postal code 4. Click "Continue" 5. Enter first name 6. Click "Continue" 7. Click "Finish" | Step 3: ""/Lovelace/12345; step 5: Ada | After step 4 error containing "First Name is required" is visible; after step 6 the URL is /checkout-step-two.html and no error is visible; after step 7 "Thank you for your order!" is visible | Medium | State | Yes |

## Coverage notes

- AC1: TC-KAN-7-01 (one item and six items as data rows), TC-KAN-7-06 (recovery path ends in order completion).
- AC2: TC-KAN-7-02, TC-KAN-7-05 (row A), TC-KAN-7-06.
- AC3: TC-KAN-7-03, TC-KAN-7-05 (row B).
- AC4: TC-KAN-7-04, TC-KAN-7-05 (indirectly: postal code is empty in both rows but is not the reported field).
- Already automated: none (eval mode, treated as no existing automation).

Assumptions:
- The story gives the message text without a prefix. The live site shows "Error: First Name is required" (and similar), so Expected checks that the error *contains* the story text rather than equals it.
- "Continue without X" means the field is left empty. Whitespace-only input is not covered because the story does not say whether it counts as missing.
- TC-KAN-7-05 assumes the form reports one field at a time, in the order first name, last name, postal code (this is how SauceDemo behaves today). The story does not define this order, so a failure there should be confirmed with the product owner before it is filed as a bug.
- Checkout with an empty cart is out of scope. Every AC starts from "Given items in the cart" and the story says nothing about an empty cart.
- Only standard_user is used. The story names no other users, and other users (for example problem_user or error_user) have known quirks that the story does not cover.
