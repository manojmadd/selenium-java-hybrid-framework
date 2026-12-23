# Healthcare e-commerce mapping

The public Toolshop demo sells tools; the flows are the ones a medicines-and-equipment store has. This table is the
translation used in the test names, feature files and the README.

| Healthcare e-commerce flow | Where it is exercised | Tests |
|---|---|---|
| Patient registration and sign-in, account lockout | Toolshop register/login | `RegistrationTests`, `LoginTests`, `login.feature` |
| Browse medicines / equipment, search, filter by category, brand, price | Toolshop catalogue | `SearchTests`, `FilterTests`, `SortPaginationTests`, `search_and_filter.feature` |
| Product detail, stock availability (out-of-stock items cannot be ordered) | Toolshop product page | `ProductDetailTests` |
| Favourites / refill list | Toolshop favourites | `FavouritesTests` |
| Order basket with quantities and totals | Toolshop cart | `CartTests`, `cart.feature` |
| Checkout: delivery address, address lookup by postcode | Toolshop checkout steps 2-3 | `CheckoutTests` |
| Payment: bank transfer, cash on delivery, card, EMI (Buy Now Pay Later), health wallet voucher (gift card) | Toolshop checkout step 4 | `PaymentMatrixTests` (Excel), `checkout_payments.feature` |
| Order history and bills | Toolshop invoices | `InvoiceTests`, `invoices.feature` |
| Order reconciliation against the order database | SQLite ledger | `LedgerReconciliationTests` |
| Support ticket with attachment | Toolshop contact form | `ContactFormTests`, `contact.feature` |
| Pharmacy back office: orders, products, users | Toolshop admin (read-only) | `AdminTests` |
| CAPTCHA + OTP login (test-hook policy) | `demo-app/captcha-login.html` | `AuthCaptchaTests`, `OtpTests`, `captcha_login.feature` |
| Prescription upload for Rx items (type, size, expiry) | `demo-app/prescription-upload.html` | `PrescriptionUploadTests`, `prescription_upload.feature` |
| Defect detection on a buggy build | with-bugs twin (`-Dtarget=with-bugs`) | same suites, expected failures listed in `docs/reports/with-bugs-run.md` |
