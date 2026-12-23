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
