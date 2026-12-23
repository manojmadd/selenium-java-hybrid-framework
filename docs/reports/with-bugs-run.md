# Smoke suite against the with-bugs twin

Same suite, same code, different target: `-Dsuite=smoke -Dtarget=with-bugs`. The twin at
https://with-bugs.practicesoftwaretesting.com ships deliberate defects; a framework that passes there is not
testing anything. Run of 2026-12-23, Chrome headless, 11 smoke tests.

| Result | Count |
|---|---|
| Passed | 5 |
| Failed | 6 |

## What the failures found

| Test | Symptom on with-bugs | Defect behind it |
|---|---|---|
| `RegistrationTests.newCustomerCanRegisterAndLogin` | `[data-test='register-form']` never becomes visible on /auth/register | Registration form broken or renamed on the twin |
| `LoginTests.customerCanLogin`, `LoginTests.wrongPasswordIsRejected`, `CheckoutTests.signedInCustomerCanOrderWithCashOnDelivery` | Same register-form timeout | Same root cause: every login test registers its own user first, so one registration defect fails all of them (by design, see decision 14) |
| `ProductDetailTests.detailMatchesCard` | Unit price on the detail page is 0 | Price not rendered on the product page |
| `CartTests.addedProductAppearsInCart` | No "Product added to shopping cart." toast after Add to cart | Confirmation toast missing |

The 5 passes (home page lists products, search filters products, product detail opens from the card, captcha hook
login, test OTP, prescription upload) are flows the twin left intact or local pages the twin does not touch.

## Reading this as a reviewer

- Each failure carries a base64 screenshot and the URL in the Extent report (`target/reports/extent-*.html`) and a
  row in the SQLite ledger (`target/ledger/test-ledger.sqlite`, table `results`).
- Four failures with one root cause is expected, not noise: fail fast on the dependency, do not hide it behind a
  shared account that happens to exist.
- Reproduce: `./mvnw verify -Dsuite=smoke -Denv=qa -Dtarget=with-bugs -Dbrowser=chrome -Dheadless=true`
