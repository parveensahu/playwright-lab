# SauceDemo pages

Base URL: `https://www.saucedemo.com` (configurable as `baseUrl`). Test id attribute: `data-test`
(set in `PlaywrightFactory`). Locators below are the ones our page objects use, in the project's
priority order (role > label/placeholder > test id > CSS).

## Product catalogue (Verified 2026-11-29, `SortData`, KAN-5 runs)

| Product | Price |
|---|---|
| Sauce Labs Onesie | $7.99 |
| Sauce Labs Bike Light | $9.99 |
| Sauce Labs Bolt T-Shirt | $15.99 |
| Test.allTheThings() T-Shirt (Red) | $15.99 |
| Sauce Labs Backpack | $29.99 |
| Sauce Labs Fleece Jacket | $49.99 |

Two products share $15.99: any price-sort expectation must say how that tie is judged.

---

## Login: `/`

Page object: `LoginPage`. Purpose: authenticate; every other page requires login.

| Element | Locator |
|---|---|
| Username | `getByPlaceholder("Username")` |
| Password | `getByPlaceholder("Password")` |
| Login button | `getByRole(BUTTON, name "Login")` |
| Error banner | `getByRole(ALERT)` (an `h3` with `data-test="error"` and `role="alert"`) |

Error texts (Verified, `users.json` + `LoginTest.invalidLoginShowsError`). The banner prefixes them
with "Epic sadface: ", so assert with `containsText`:

| Input | Message contains |
|---|---|
| empty username (also: both empty) | `Username is required` |
| empty password | `Password is required` |
| wrong password / unknown user | `Username and password do not match any user in this service` |
| `locked_out_user` | `Sorry, this user has been locked out` |

Opening a protected page without login (e.g. `/inventory.html`) shows this page with
`You can only access '/inventory.html' when you are logged in` (Verified, `StorageStateLab`).
Login state is a cookie `session-username` (Verified, Lab 1 `storageState`).

## Products (inventory): `/inventory.html`

Page object: `InventoryPage` (extends `BasePage`). Purpose: list, sort and add products.

| Element | Locator |
|---|---|
| Product cards | `getByTestId("inventory-item")` (6 for every user) |
| Card name / price | `getByTestId("inventory-item-name")` / `getByTestId("inventory-item-price")`, read per card via `products()` |
| Add to cart (per card) | card `.getByRole(BUTTON, name "Add to cart")`; becomes "Remove" after adding |
| Sort dropdown | `getByRole(COMBOBOX, name "Sort products")` (Verified on the live page 2026-11-29; earlier notes said it had no name) |
| Active sort label | `getByTestId("active-option")` |

Known behaviours:
- Sort options: "Name (A to Z)" (default), "Name (Z to A)", "Price (low to high)", "Price (high to low)";
  values `az`, `za`, `lohi`, `hilo`. (Verified)
- The chosen sort **resets to "Name (A to Z)"** after leaving the page and coming back. (Reported in
  the KAN-5 review; whether that is correct is an open product-owner question.)
- `count()` / `allTextContents()` do not wait: right after login they can return 0 / empty. Use
  `assertThat(...).hasCount(6)` or `products()` (which waits). (Verified, Step 5)

## Header (every logged-in page)

Page object: `BasePage`.

| Element | Locator |
|---|---|
| Cart link | `getByTestId("shopping-cart-link")` |
| Cart badge | `getByTestId("shopping-cart-badge")` |

The badge is **absent** when the cart is empty (not a "0" badge); assert `isHidden()`. (Verified,
`CheckoutTest.endToEndPurchase` after the order)

## Cart: `/cart.html`

Page object: `CartPage`. Line items `getByTestId("inventory-item")`; Checkout `getByRole(BUTTON, name "Checkout")`.

## Checkout, your information: `/checkout-step-one.html`

Page object: `CheckoutInfoPage`.

| Element | Locator |
|---|---|
| First / Last name, postal code | `getByPlaceholder("First Name")`, `"Last Name"`, `"Zip/Postal Code"` |
| Continue | `getByRole(BUTTON, name "Continue")` |
| Error | `getByTestId("error")` |

- Missing first name: message contains `First Name is required` (Verified, `CheckoutTest.checkoutRequiresFirstName`).
- `Last Name is required`, `Postal Code is required`: stated in KAN-7; not yet automated here.
- Messages are prefixed "Error: " and appear **one at a time** in field order (Reported by the
  test-designer from the live site; not yet verified by a test).

## Checkout, overview: `/checkout-step-two.html`

Page object: `CheckoutOverviewPage`. Items `getByTestId("inventory-item")`, `getByTestId("subtotal-label")`
("Item total: $39.98" for Backpack + Bike Light, Verified), `getByTestId("total-label")` (includes tax),
Finish `getByRole(BUTTON, name "Finish")`.

## Checkout, complete: `/checkout-complete.html`

Page object: `CheckoutCompletePage`. Header `getByTestId("complete-header")` = "Thank you for your order!"
(Verified). The cart is emptied (badge gone) after the order (Verified).

## Not modelled yet

Product detail page (`/inventory-item.html?id=N`), burger menu (logout, reset app state), footer.
