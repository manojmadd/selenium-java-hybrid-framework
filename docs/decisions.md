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
