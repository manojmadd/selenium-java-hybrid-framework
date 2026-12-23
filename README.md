# selenium-java-hybrid-framework

Hybrid data-driven UI automation framework: **Java 21 · Selenium 4 · TestNG · Cucumber · Maven**, run against the
public [Toolshop](https://practicesoftwaretesting.com) e-commerce demo and its
[with-bugs twin](https://with-bugs.practicesoftwaretesting.com), with the flows mapped to a healthcare e-commerce
domain (medicines, medical equipment, prescriptions, payments).

> Work in progress. Milestone 1 of 9: scaffold, configuration, driver layer, first smoke pack.

## Quick start

Requirements: JDK 21 and Chrome or Edge. Maven comes from the wrapper, browser drivers from Selenium Manager.

```bash
./mvnw verify -Dsuite=smoke -Denv=qa -Dbrowser=chrome -Dheadless=true
```

| Switch | Values | Default |
|---|---|---|
| `-Dsuite` | `smoke`, `regression`, `crossbrowser` (more per milestone) | `smoke` |
| `-Denv` | `dev`, `qa`, `prod` → `src/test/resources/config/<env>.properties` | `qa` |
| `-Dbrowser` | `chrome`, `edge`, `firefox` | `chrome` |
| `-Dheadless` | `true`, `false` | `true` |
| `-Dgrid` | `true` sends the same options to a Selenium Grid hub (`grid.url`) | `false` |
| `-Dtarget` | `main`, `with-bugs` (same suite, defect-seeded build) | `main` |

Quality gates run on every build: Spotless (google-java-format), Checkstyle (bans `Thread.sleep` and `System.out`),
Maven Enforcer (JDK 21+, Maven 3.9+).

## Layout

```
src/main/java/io/github/manojmadd/framework
├─ config/      Owner typed config, Environment + Target enums, ConfigManager
├─ driver/      ThreadLocal DriverManager, DriverFactory (local + Grid), OptionsFactory
├─ pages/       BasePage (explicit waits, safe actions) + page objects per area
├─ components/  Header and other shared widgets
└─ utils/       WaitUtils, ScreenshotUtils, ... (25+ by milestone 5)
src/test/java/io/github/manojmadd/tests
├─ base/        BaseTest: one browser per test method, browser from suite parameter or -Dbrowser
└─ <area>/      TestNG classes, grouped smoke / regression / ...
src/test/resources
├─ config/      dev | qa | prod .properties, log4j2.xml
└─ suites/      smoke.xml, crossbrowser.xml, regression.xml
```

## Roadmap

| M | Scope |
|---|---|
| 1 | Scaffold, config, driver layer, smoke pack (this) |
| 2 | ExtentReports, listeners, retry analyzer, parallel suites |
| 3 | Shop and auth pages and suites |
| 4 | Cart, checkout, 5 payment methods, Excel data matrix |
| 5 | Local pages: CAPTCHA / OTP / prescription upload (test-hook policy), admin, support |
| 6 | Cucumber BDD layer on the TestNG runner |
| 7 | SQLite ledger, JDBC reconciliation, with-bugs defect report |
| 8 | Jenkins, GitHub Actions, GitLab CI, Grid, Docker |
| 9 | Docs: architecture, decisions, domain mapping |

## License

MIT
