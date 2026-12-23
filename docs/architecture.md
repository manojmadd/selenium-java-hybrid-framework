# Architecture

```
                 ┌───────────────────────── run switches ─────────────────────────┐
                 │ -Dsuite  -Denv  -Dbrowser  -Dheadless  -Dgrid  -Dtarget  -Dretry │
                 └──────────────────────────────┬────────────────────────────────┘
                                                ▼
   TestNG suites (smoke · regression · payments · captcha · crossbrowser · bdd)
   ┌──────────────────────┐   ┌──────────────────────────┐
   │ tests/* (TestNG)     │   │ bdd/* (Cucumber runner,  │     listeners (ServiceLoader):
   │ BaseTest: 1 browser  │   │ hooks, steps, context)   │     TestListener · SuiteListener ·
   │ per @Test method     │   │ 1 browser per scenario   │     RetryTransformer
   └──────────┬───────────┘   └────────────┬─────────────┘            │
              └──────────────┬─────────────┘                          ▼
                             ▼                              reporting/: ExtentReports (Spark),
                 pages/* + components/*                      StepLogger (masks secrets), screenshots
          BasePage (plain By, explicit waits only)                    │
          shop · auth · account · checkout · support ·                ▼
          admin · local (demo pages)                        db/TestLedger (SQLite, JDBC):
                             │                               runs · results · orders
                             ▼
                 driver/: DriverManager (ThreadLocal) → DriverFactory → OptionsFactory
                 local Chrome/Edge/Firefox via Selenium Manager, or RemoteWebDriver on a Grid
                             │
                             ▼
     Toolshop (practicesoftwaretesting.com, with-bugs twin)      demo-app/ via LocalDemoServer (JDK file server)
```

## Layers and their one job

| Layer | Package | Rule |
|---|---|---|
| Config | `config` | Owner typed interface, `config/<env>.properties`, system properties win. No magic strings in tests. |
| Driver | `driver` | ThreadLocal driver, one factory, options isolated per run (fresh profile, downloads to `target/downloads`). |
| Pages | `pages`, `components` | Plain `By`, `data-test` first; every wait is explicit and named; no assertions, no sleeps. |
| Data | `data` | Immutable records, Datafaker builders, Excel/JSON readers in `utils`. |
| Utilities | `utils` | 19 small libraries (waits, prices, cards, Excel, JSON, files, JS, windows, tables, alerts, frames...). |
| Reporting | `reporting` | Extent + Log4j2 + screenshots, registered through `META-INF/services`, zero annotations in tests. |
| Ledger | `db` | SQLite via JDBC: run history and order reconciliation. |
| Tests | `tests`, `bdd` | Arrange with flows, act through pages, assert with AssertJ. |

## Why this shape

- **Hybrid** = page objects for structure + data-driven rows (Excel matrix, JSON) + shared utilities + a BDD front door.
- **One browser per test** keeps failures independent and lets `parallel="methods"` run 3-4 wide on a laptop.
- **Fresh users per test**: the public demo locks accounts after three wrong passwords and resets data hourly; nothing
  depends on shared state (see `docs/decisions.md`).
- **CAPTCHA policy** is code: `CaptchaComponent` only uses hooks the application exposes in test environments
  (`docs/captcha-policy.md`).
