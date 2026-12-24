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

> **Status: complete.** Every milestone is built, pushed and verified; the GitHub Actions gate is green.
> This is one of three frameworks that share the same design approach:
> [playwright-ts-framework](https://github.com/manojmadd/playwright-ts-framework) (UI + API + SQL, TypeScript) ·
> **selenium-java-hybrid-framework** (this repo: web UI, Java) ·
> [rest-assured-api-framework](https://github.com/manojmadd/rest-assured-api-framework) (the API layer of the same shop, Java).

| | |
|---|---|
| **TestNG tests** | 78 methods → 92 executions per browser (Excel payment matrix 12 rows, registration data rows) |
| **Cucumber scenarios** | 13 across 8 feature files, same page objects |
| **Page objects / components** | 25 / 6, plain `By`, `data-test` first, explicit waits only |
| **Utilities** | 19 small libraries: waits, money, cards (Luhn), Excel, JSON, files/downloads, JS, windows, tables, alerts, frames, random, strings, retry, upload, env |
| **Reports** | ExtentReports Spark (base64 screenshot + URL on failure), Cucumber HTML/JSON, Log4j2 file log, SQLite ledger |
| **Pipelines** | Jenkinsfile (Toolshop, nightly regression), GitHub Actions (local-pages gate + manual Toolshop), GitLab CI, Selenium Grid compose, Dockerfile |

## Contents

1. [Run it yourself](#run-it-yourself) (prerequisites, first run, picking tests, reports, Grid, CI, troubleshooting)
2. [Healthcare domain mapping](#healthcare-domain-mapping)
3. [CAPTCHA policy](#captcha-policy-in-one-paragraph)
4. [Layout](#layout)
5. [CI](#ci)
6. [Design notes](#design-notes)

## Run it yourself

### 1. Prerequisites

| Tool | Version | Check |
| --- | --- | --- |
| JDK | 21 or newer ([Temurin](https://adoptium.net) works), `JAVA_HOME` pointing at it | `java -version` |
| Browser | Chrome, Edge or Firefox installed normally | |
| Git | any recent | `git --version` |
| Internet | Toolshop is a public demo; only the `captcha` suite runs fully offline | |

Maven is **not** required: the wrapper (`mvnw` / `mvnw.cmd`) downloads Maven 3.9 on first use. Browser drivers are
**not** required: Selenium Manager fetches the matching driver for the installed browser automatically.

### 2. First run (about five minutes, most of it downloading dependencies)

```bash
git clone https://github.com/manojmadd/selenium-java-hybrid-framework.git
cd selenium-java-hybrid-framework
./mvnw verify -Dsuite=smoke -Dbrowser=chrome -Dheadless=true
```

**Windows (PowerShell or Command Prompt):** replace `./mvnw` with `.\mvnw.cmd` in every command on this page.

The build compiles, runs the formatting and style gates, then the smoke suite, and ends with `BUILD SUCCESS` and a
line like `Tests run: N, Failures: 0`. The console log shows each step (`Type ... into [data-test='email']`); the
Extent report path is printed at the end.

Prefer a run that touches nothing on the internet? The local pages (CAPTCHA, OTP, prescription upload) are served
in-process on port 8085:

```bash
./mvnw verify -Dsuite=captcha
```

### 3. Pick what to run

| Goal | Command |
| --- | --- |
| A suite | `./mvnw verify -Dsuite=regression` (see the switch table below for all suites) |
| Another browser | `./mvnw verify -Dsuite=smoke -Dbrowser=firefox` (`chrome`, `edge`, `firefox`) |
| Watch the browser | add `-Dheadless=false` |
| One test class | `./mvnw verify -Dtest=LoginTests` (the suite XML is ignored, listeners still apply) |
| One test method | `./mvnw verify -Dtest=LoginTests#customerCanLogin` |
| Cucumber scenarios | `./mvnw verify -Dsuite=bdd` · by tag: `./mvnw verify -Dsuite=bdd "-Dcucumber.filter.tags=@smoke"` |
| The defect-seeded build | `./mvnw verify -Dsuite=smoke -Dtarget=with-bugs` (expected to fail where the build is buggy: [report](docs/reports/with-bugs-run.md)) |
| Retry flaky tests | add `-Dretry=1` (retried tests are labelled in the report) |
| Compile and gates only, no tests | `./mvnw -DskipTests verify` |
| Fix formatting | `./mvnw spotless:apply` |

| Switch | Values | Default |
|---|---|---|
| `-Dsuite` | `smoke` · `regression` · `payments` · `captcha` · `crossbrowser` · `bdd` | `smoke` |
| `-Denv` | `dev` (with-bugs twin) · `qa` · `prod` → `src/test/resources/config/<env>.properties` | `qa` |
| `-Dbrowser` | `chrome` · `edge` · `firefox` (the crossbrowser suite sets its own) | `chrome` |
| `-Dheadless` | `true` · `false` | `true` |
| `-Dtarget` | `main` · `with-bugs` (same suite, defect-seeded build) | `main` |
| `-Dretry` | retries per failed test (RetryAnalyzer, flaky label in the report) | `0` |
| `-Dgrid` | `true` sends the same options to a Selenium Grid (`-Dgrid.url`) | `false` |

The test classes live under `src/test/java/io/github/manojmadd/tests`: `LoginTests`, `RegistrationTests`,
`ForgotPasswordTests`, `SearchTests`, `FilterTests`, `SortPaginationTests`, `ProductDetailTests`, `FavouritesTests`,
`ProfileTests`, `CartTests`, `CheckoutTests`, `PaymentMatrixTests`, `InvoiceTests`, `ContactFormTests`, `AdminTests`,
`AuthCaptchaTests`, `OtpTests`, `PrescriptionUploadTests`, `LedgerReconciliationTests`.

### 4. Read the results

| Output | Where |
| --- | --- |
| Extent report (one per run, screenshot on failure) | `target/reports/extent-<timestamp>.html` |
| Cucumber report | `target/reports/cucumber.html`, `target/reports/cucumber.json` |
| Surefire / JUnit XML (for CI tools) | `target/surefire-reports/` |
| Screenshots | `target/screenshots/` |
| Order ledger (SQLite) | `target/ledger/test-ledger.sqlite` |
| Framework log | `logs/framework.log` |

### 5. Run it on a Selenium Grid or in Docker

```bash
docker compose -f docker/docker-compose.grid.yml up -d        # hub + chrome, edge, firefox nodes on :4444
./mvnw verify -Dsuite=smoke -Dgrid=true -Dgrid.url=http://localhost:4444
```

To run the tests themselves in a container (browsers stay on the Grid nodes):

```bash
docker build -f docker/Dockerfile -t toolshop-ui-tests .
docker run --rm --network host -e SUITE=smoke -e GRID_URL=http://localhost:4444 toolshop-ui-tests
```

### 6. Run it in CI

- **GitHub Actions**, automatic (`ci.yml`, the badge): static checks, then the local demo pages on Chrome and
  Firefox and the `@local` Cucumber scenarios. Hosted runners cannot reach Toolshop honestly (see [CI](#ci)).
- **GitHub Actions, Toolshop by hand** (`toolshop.yml`): **Actions → Toolshop suites → Run workflow**, choose suite,
  environment and browser. It needs a self-hosted runner label (home or office machine); `ubuntu-latest` hits the
  Cloudflare challenge.
- **Jenkins** (`Jenkinsfile`): create a Pipeline job "from SCM" pointing at this repo; parameters
  suite/env/browser/headless/retry/grid, weekday timer for the regression, JUnit and HTML published.
- **GitLab CI** (`.gitlab-ci.yml`): push the repo to GitLab; it runs with a `selenium/standalone-chrome` service.

### 7. If something goes wrong

| Symptom | Cause and fix |
| --- | --- |
| `JAVA_HOME is not defined` / `java` not found | Install JDK 21 and point `JAVA_HOME` at it; `./mvnw -v` must print Java 21 |
| Page shows "Just a moment..." and every Toolshop test fails | Cloudflare bot challenge: datacenter IPs, some VPNs and CI runners get it. Run from a normal connection; this framework never bypasses it |
| HTTP 423 / "account locked" on the shared demo customer | Three wrong passwords lock an account for an hour. Tests register their own users; do not sign in by hand with wrong passwords |
| A product or filter test fails right after the hour | The demo resets its data hourly; rerun or add `-Dretry=1` |
| `Thread.sleep` or `System.out` fails Checkstyle | By design: use `WaitUtils` and the logger |
| Spotless reports formatting violations | `./mvnw spotless:apply`, then rerun |
| Port 8085 already in use | Another local server is running; change `local.port` in the env properties file |
| Edge or Firefox not found | Install the browser; Selenium Manager only downloads the driver, not the browser |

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

Quality gates run on every build: Spotless (google-java-format), Checkstyle (bans `Thread.sleep` and `System.out`),
Maven Enforcer (JDK 21+, Maven 3.9+).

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

## Related repositories

| Repository | Stack | Scope |
| --- | --- | --- |
| [playwright-ts-framework](https://github.com/manojmadd/playwright-ts-framework) | Playwright, TypeScript, zod, node:sqlite | UI on 3 engines + API + SQL reconciliation |
| **selenium-java-hybrid-framework** (this one) | Java 21, Selenium 4, TestNG, Cucumber | Web UI, CAPTCHA/OTP policy, payment matrix, Grid |
| [rest-assured-api-framework](https://github.com/manojmadd/rest-assured-api-framework) | Java 21, REST Assured 7, TestNG, Cucumber, Karate, WireMock | REST API of the same shop, contract tests, mocked gateway |

## License

MIT
