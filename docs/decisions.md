# Decisions and lessons

Short notes on choices that are not obvious from the code, newest first.

## M1

1. **Surefire pinned to 3.5.x.** Surefire 3.6+ runs TestNG on the JUnit Platform and cannot read TestNG suite XML
   files (`suiteXmlFiles` is rejected). The framework is built on suites (groups, `parallel`, `<parameter browser>`),
   so the last 3.5 release is used on purpose.
2. **Explicit waits only, implicit wait = 0.** Mixing the two makes every failed lookup wait twice and hides the real
   timing of the page. Checkstyle bans `Thread.sleep`.
3. **Plain `By` fields, no PageFactory.** `@FindBy` proxies hide when a lookup happens and go stale on Angular
   re-renders; a `By` passed through `BasePage` always waits at the moment of use.
4. **`data-test` first.** Toolshop ships `data-test` on every control; those survive restyling. XPath only where text
   or structure is the only handle (product card by name).
5. **Search is a three-step render.** The caption and the "N products found" line appear before the grid is swapped,
   and the count line briefly shows the previous total. "Search done" is therefore: the count line names the query
   and the number of cards equals the announced count. Waiting on the caption alone produced stale element errors
   and a wrong card list.
6. **Card locator must be the anchor.** `[data-test^='product-']` also matches `product-name` and `product-price`
   inside each card (27 hits for 9 products); the locator is `a.card[data-test^='product-']`.
7. **One browser per test method.** Slower than one per class, but tests never share state and parallel methods are
   safe. Login state will come from the API or a cookie later if speed becomes a problem.
8. **Isolated browser profile.** Chrome/Edge are started with a fresh profile, password manager off and a download
   directory under `target/`; the machine's personal sign-ins are never touched.
9. **Where tests run on the author's laptop.** The IDE/assistant shells on this machine block loopback TCP, which the
   JVM uses for NIO pipes on Windows, so Selenium cannot start a driver there; runs happen in a normal terminal. The
   framework itself has no such constraint (CI runners are fine).

## M2

10. **Listeners via `META-INF/services/org.testng.ITestNGListener`.** TestNG loads them with the ServiceLoader, so
    every suite XML and every IDE run gets reporting and retries without `<listeners>` blocks or `@Listeners`.
11. **Screenshot in `onTestFailure`, not in `@AfterMethod`.** TestNG runs the listener before the after-method, so
    the driver is still alive and the capture shows the page exactly as the assertion saw it. The image is embedded
    as base64 (report is a single portable file) and also saved under `target/screenshots`.
12. **Retries default to 0.** `-Dretry=1` is set only in CI; a retried failure is logged as a warning ("flaky") so it
    stays visible. Retrying locally hides timing bugs that should be fixed in the page object.
13. **Steps logged through `StepLogger`.** Page objects call one helper that writes to Log4j and to the current
    Extent node; values typed into a password field are masked.

## M3

14. **No test depends on the shared demo customer for login.** Toolshop locks an account after three wrong passwords
    (HTTP 423, until the data reset) and the demo customer is used by everyone on the internet; it was locked within
    the first regression run. Every login-dependent test registers its own user (about five seconds) and the lockout
    rule itself became a test.
15. **Filter checkboxes are located by label text.** The `data-test` values on category and brand inputs embed database
    ids that change on every data reset, so they are useless as locators across days.
    `//label[normalize-space()='Hammer']/input[starts-with(@data-test,'category-')]` survives resets.
16. **"The grid changed" is the wait after any filter, sort, page or reset.** `HomePage.refreshGrid` snapshots the
    product names before the action and waits until they differ. Waiting for the caption or the spinner alone left
    the previous products on screen.
17. **Empty-state copy is not a loaded signal.** The favourites page renders "There are no favorites yet" while the
    request is still in flight; the page gives the cards a short grace period before concluding the list is empty.
18. **Passwords are random.** Toolshop rejects passwords that appear in known breaches ("Welcome01!" does), so the
    builder generates a unique strong password per user.
19. **A negative login must wait for its own response.** The previous error element is removed and re-rendered by
    Angular on submit; `loginExpectingError` waits for the old element to go stale so the third wrong attempt is not
    read as the second's message.

## M4

20. **The postcode lookup owns street, city and state.** Every Toolshop address form calls
    `GET /postcode-lookup?country=&postcode=&house_number=` once those three are filled and patches street, city and
    state with the answer about a second later. Registration therefore fills country, postal code and house number
    first, waits for the lookup (`AddressLookup`), and only then types its own street/city/state; the checkout address
    step waits after the house number and the invoice is compared with what the form held, not with the builder.
21. **Cart rows are found by title with the NBSP translated away.** The title cell ends in a non-breaking space that
    XPath's `normalize-space()` keeps; `translate(., '\u00a0', ' ')` first. `texts()` uses `String.strip()` for the
    same reason.
22. **Payment data lives in Excel, generated from code.** `tools/GeneratePaymentMatrix.java` writes
    `testdata/payment_matrix.xlsx`; the sheet is what the DataProvider reads, the generator is what git reviews.
23. **Async prefill before typing.** The checkout address step patches the profile address in after it renders, and an
    empty invoice list shows a bare table header, so both pages wait (bounded) before anything is typed or read.

## M5

24. **The local pages are served in-process by the JDK.** `LocalDemoServer` uses `com.sun.net.httpserver.SimpleFileServer`
    (JDK 18+) on the loopback interface, started lazily by the first local page object and stopped by a shutdown hook.
    No Node, no Docker, no extra install, and the same code path on a developer laptop, Jenkins and GitHub Actions.
25. **CAPTCHA is answered only through a hook the application exposes on purpose.** `CaptchaComponent.solveViaTestHook`
    reads `data-captcha-token` (present in `?mode=qa` only); without it the component throws
    `CaptchaNotAutomatableException` and the test skips with that reason. Readable math challenges are parsed. Full
    reasoning in `docs/captcha-policy.md`.
26. **Admin is read-only and skips when locked.** The demo admin account is shared with the internet; the suite never
    edits or deletes through it, and a locked account turns the admin tests into skips with the lockout message, not
    failures.
27. **File fixtures are tiny and real.** `valid.pdf` is a 430-byte hand-written PDF, `valid.png` a 1x1 pixel; the 2 MB+
    file is generated into `target/fixtures` at run time (`FileUtils.ofSize`) so no large binary lives in git.
28. **No `Thread.sleep`, not even in utilities.** Checkstyle bans it; the download poll and the stale-element retry
    are `FluentWait`s with a declared timeout and polling interval.

## M6

29. **The Cucumber runner lives outside the `tests` package.** The regression suite scans `io.github.manojmadd.tests.*`;
    a runner in there would execute every feature a second time. `io.github.manojmadd.bdd.RunCucumberTest` runs only
    through `-Dsuite=bdd`.
30. **No DI container for steps.** One scenario runs on one thread, so a `ThreadLocal` map (`ScenarioContext`) carries
    the registered user, the cart and the invoice between step classes. PicoContainer would add a dependency to solve a
    problem the threading model does not have.
31. **Steps call page objects, never WebDriver.** The feature layer is a second front door to the same page layer the
    TestNG tests use; a locator change is still one edit.

## M7

32. **A SQLite ledger records runs, results and orders.** `TestLedger` (plain JDBC, `target/ledger/test-ledger.sqlite`)
    is written by the listeners for every outcome and by the checkout flow for every order the suite places. The
    reconciliation test compares the invoice the UI shows with the order row written at checkout: the same shape as
    reconciling an order database in a real project, without depending on one.
33. **Results in a database, not only in HTML.** CI can ask "how many retries this week" with a query; the Extent and
    Cucumber reports stay for humans.

## M8

34. **Pipelines are parameters over one Maven command.** Jenkinsfile, GitHub Actions and GitLab CI all end in
    `./mvnw verify -Dsuite -Denv -Dbrowser -Dheadless -Dretry -Dgrid`; nothing in CI knows about TestNG or page objects.
35. **Grid is optional and declarative.** `docker/docker-compose.grid.yml` brings up hub + Chrome/Edge/Firefox nodes;
    `-Dgrid=true` switches `DriverFactory` to `RemoteWebDriver`, and `UploadUtils` sets a `LocalFileDetector` so file
    uploads still work on a node.

## CI after the first runs

36. **The GitHub gate runs only what a hosted runner can reach honestly.** Run 2 and 3 failed every Toolshop test
    with the page title `Just a moment...`: Cloudflare challenges headless browsers on datacenter IPs. That is bot
    detection, and the captcha policy applies to it as it does to a CAPTCHA box: no user-agent games, no stealth
    drivers, no solver. So `ci.yml` runs the static checks, the local demo pages on Chrome and Firefox and the
    `@local` Cucumber scenarios, and stays green for the right reasons; the Toolshop suites run where a real browser
    on a normal network would, from Jenkins (`Jenkinsfile`, nightly regression by timer) or the manual
    `toolshop.yml` workflow on a self-hosted runner.
37. **Failures log URL, title and the first words of the page.** The screenshot lives in an artifact that takes a
    download to see; one `WARN` line in the console log told the Cloudflare story immediately. Cheap evidence first,
    rich evidence second.
