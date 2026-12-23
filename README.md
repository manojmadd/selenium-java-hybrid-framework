# selenium-java-hybrid-framework

[![UI tests](https://github.com/manojmadd/selenium-java-hybrid-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/manojmadd/selenium-java-hybrid-framework/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white)
![Selenium 4](https://img.shields.io/badge/Selenium-4.55-43B02A?logo=selenium&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-7.13-DD0031)
![Cucumber](https://img.shields.io/badge/Cucumber-8-23D96C?logo=cucumber&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

Hybrid UI automation framework in **Java 21 · Selenium 4 · TestNG · Cucumber · Maven**, built against the public
[Toolshop](https://practicesoftwaretesting.com) e-commerce demo and its
[with-bugs twin](https://with-bugs.practicesoftwaretesting.com), with two small local pages for the flows a public
demo cannot offer (CAPTCHA + OTP login, prescription upload). The flows are mapped to a **healthcare e-commerce**
domain: medicines and equipment, prescriptions, five payment methods, order history, pharmacy back office.

| | |
|---|---|
| **TestNG tests** | 78 methods → 92 executions per browser (Excel payment matrix 12 rows, registration data rows) |
| **Cucumber scenarios** | 13 across 8 feature files, same page objects |
| **Page objects / components** | 25 / 6, plain `By`, `data-test` first, explicit waits only |
| **Utilities** | 19 small libraries: waits, money, cards (Luhn), Excel, JSON, files/downloads, JS, windows, tables, alerts, frames, random, strings, retry, upload, env |
| **Reports** | ExtentReports Spark (base64 screenshot + URL on failure), Cucumber HTML/JSON, Log4j2 file log, SQLite ledger |
| **Pipelines** | Jenkinsfile (Toolshop, nightly regression), GitHub Actions (local-pages gate + manual Toolshop), GitLab CI, Selenium Grid compose, Dockerfile |

## Quick start

Requirements: JDK 21 and Chrome, Edge or Firefox. Maven comes from the wrapper, browser drivers from Selenium Manager.

```bash
./mvnw verify -Dsuite=smoke -Denv=qa -Dbrowser=chrome -Dheadless=true
```

| Switch | Values | Default |
|---|---|---|
| `-Dsuite` | `smoke` · `regression` · `payments` · `captcha` · `crossbrowser` · `bdd` | `smoke` |
| `-Denv` | `dev` (with-bugs twin) · `qa` · `prod` → `src/test/resources/config/<env>.properties` | `qa` |
| `-Dbrowser` | `chrome` · `edge` · `firefox` (the crossbrowser suite sets its own) | `chrome` |
| `-Dheadless` | `true` · `false` | `true` |
| `-Dtarget` | `main` · `with-bugs` (same suite, defect-seeded build) | `main` |
| `-Dretry` | retries per failed test (RetryAnalyzer, flaky label in the report) | `0` |
| `-Dgrid` | `true` sends the same options to a Selenium Grid (`-Dgrid.url`) | `false` |

After a run: `target/reports/extent-*.html`, `target/reports/cucumber.html`, `target/screenshots/`,
`target/ledger/test-ledger.sqlite`, `logs/framework.log`.

Quality gates run on every build: Spotless (google-java-format), Checkstyle (bans `Thread.sleep` and `System.out`),
Maven Enforcer (JDK 21+, Maven 3.9+).

## Healthcare domain mapping

| Healthcare e-commerce flow | Exercised on | Tests |
|---|---|---|
| Patient registration, sign-in, account lockout | Toolshop auth | `RegistrationTests`, `LoginTests`, `login.feature` |
| Browse medicines / equipment: search, category, brand, price, sort, pagination | Toolshop catalogue | `SearchTests`, `FilterTests`, `SortPaginationTests`, `search_and_filter.feature` |
| Product detail and stock (out-of-stock cannot be ordered) | Toolshop product page | `ProductDetailTests` |
| Favourites / refill list, profile | Toolshop account | `FavouritesTests`, `ProfileTests` |
| Order basket: quantities, line and order totals | Toolshop cart | `CartTests`, `cart.feature` |
| Checkout: sign-in or guest, delivery address with postcode lookup | Toolshop checkout | `CheckoutTests` |
| Payment: bank transfer, cash on delivery, card, EMI (Buy Now Pay Later), health-wallet voucher (gift card) | Toolshop checkout | `PaymentMatrixTests` (Excel, 12 rows), `checkout_payments.feature` |
| Order history and bills | Toolshop invoices | `InvoiceTests`, `invoices.feature` |
| Order reconciliation against the order database | SQLite ledger (JDBC) | `LedgerReconciliationTests` |
| Support ticket with attachment | Toolshop contact | `ContactFormTests`, `contact.feature` |
| Pharmacy back office: orders, products, users (read-only) | Toolshop admin | `AdminTests` |
| CAPTCHA + OTP login, test-hook policy | `demo-app/captcha-login.html` | `AuthCaptchaTests`, `OtpTests`, `captcha_login.feature` |
| Prescription upload: type, size, expiry | `demo-app/prescription-upload.html` | `PrescriptionUploadTests`, `prescription_upload.feature` |
| Defect detection on a buggy build | with-bugs twin | [docs/reports/with-bugs-run.md](docs/reports/with-bugs-run.md) |

## CAPTCHA policy in one paragraph

A CAPTCHA is answered only through a hook the application exposes on purpose in test environments (here
`data-captcha-token` in `?mode=qa`, like reCAPTCHA's test keys). Without the hook the component throws
`CaptchaNotAutomatableException` and the test **skips with the reason** in the report; nothing reads pixels or calls a
solver. Readable challenges ("7 + 5 = ?") are parsed. Details: [docs/captcha-policy.md](docs/captcha-policy.md).

## Layout

```
demo-app/                          captcha-login.html · prescription-upload.html (served in-process by LocalDemoServer)
src/main/java/io/github/manojmadd/framework
├─ config/       Owner typed config, Environment + Target, ConfigManager
├─ driver/       ThreadLocal DriverManager, DriverFactory (local + Grid), OptionsFactory
├─ pages/        BasePage + shop · auth · account · checkout · support · admin · local
├─ components/   Header, FilterPanel, Pagination, Toast, AddressLookup, CaptchaComponent
├─ data/         User record + Datafaker builder, PaymentMethod, PaymentDetails
├─ utils/        19 utilities (see table above)
├─ reporting/    ExtentManager, StepLogger (masks secrets), TestListener, SuiteListener, RetryAnalyzer
├─ db/           TestLedger (SQLite via JDBC)
└─ server/       LocalDemoServer (JDK SimpleFileServer)
src/test/java/io/github/manojmadd
├─ tests/        BaseTest + ShopFlows, then auth · shop · account · cart · checkout · support · admin · local · ledger
└─ bdd/          RunCucumberTest, ScenarioContext, hooks, steps
src/test/resources
├─ config/       dev | qa | prod .properties, log4j2.xml
├─ suites/       smoke · regression · payments · captcha · crossbrowser · bdd
├─ features/     8 feature files
└─ testdata/     payment_matrix.xlsx, prescriptions/, contact/
docs/            architecture · decisions (37) · captcha-policy · domain-mapping · reports/with-bugs-run
Jenkinsfile · .github/workflows/{ci,toolshop}.yml · .gitlab-ci.yml · docker/
```

## CI

- **GitHub Actions** (`ci.yml`, the badge): static checks, then the local demo pages on Chrome and Firefox and the
  `@local` Cucumber scenarios. That is everything a GitHub-hosted runner can reach honestly: the public Toolshop
  answers datacenter IPs with a Cloudflare "Just a moment..." challenge, and this framework does not bypass bot
  detection (see the captcha policy). `toolshop.yml` runs any Toolshop suite by hand on a self-hosted runner.
- **Jenkins** (`Jenkinsfile`): the Toolshop pipeline. Parameters suite/env/browser/headless/retry/grid, a weekday
  timer that runs the full regression, JUnit + HTML publishing, optional Grid from `docker/docker-compose.grid.yml`.
- **GitLab CI**: same shape with a `selenium/standalone-chrome` service.

## Design notes

Every non-obvious choice is written down with its reason in [docs/decisions.md](docs/decisions.md): why fresh users per
test (the demo locks accounts after three wrong passwords and resets hourly), why filter checkboxes are located by
label text, why "the grid changed" is the wait, why the postcode lookup owns the address fields, why Surefire is pinned,
why there is no `Thread.sleep` anywhere. Architecture: [docs/architecture.md](docs/architecture.md).

## License

MIT
