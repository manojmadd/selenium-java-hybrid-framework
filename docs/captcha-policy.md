# CAPTCHA and OTP policy

CAPTCHA exists to stop automation. A test suite that "beats" a CAPTCHA has either broken the control
or depends on a paid solving service: both are fragile, both are against most sites' terms, and
neither tells you anything about the application. This framework therefore never reads captcha
pixels, never calls a solver and never retries until the image happens to be readable.

## What the framework does instead

| Challenge | Test environment | Production-like | Framework behaviour |
|---|---|---|---|
| Canvas captcha on login | Application exposes the answer in a `data-captcha-token` attribute (`?mode=qa`) | No hook | `CaptchaComponent.solveViaTestHook()` reads the hook. Without one it throws `CaptchaNotAutomatableException`; the test converts that to a TestNG skip, so the report says *why* the scenario did not run. |
| Math captcha on registration (`7 + 5 = ?`) | Readable text | Readable text | `RegisterWithMathCaptchaPage.solveMathChallenge()` parses the question. A challenge the page states in plain text is legitimate to automate. |
| OTP after login | Fixed `123456` | A real code "sent" to the phone, never on the page | `OtpPage.enterTestOtp()`. Wrong, malformed and three-strikes negatives are tested too. |

This mirrors how real products handle it: reCAPTCHA publishes test site keys that always pass,
payment gateways publish test card numbers, SMS providers offer test credentials that deliver a
known code. Automation uses the door the application opened on purpose for test environments.

## How it shows up in a run

- `-Denv=qa` (default): `local.mode=qa`, hooks on, all captcha tests execute.
- `-Denv=prod`: `local.mode=prod`, hooks off, captcha and OTP tests **skip** with
  "Captcha has no test hook on this environment; not automatable by policy".
  `prodModeHasNoHookAndSkips` still runs: it proves the component refuses rather than guesses.

## Where it lives

- `demo-app/captcha-login.html` + `js/captcha-login.js`: the page under test (served by `LocalDemoServer`).
- `components/CaptchaComponent`, `exceptions/CaptchaNotAutomatableException`.
- `pages/local/CaptchaLoginPage`, `OtpPage`, `RegisterWithMathCaptchaPage`.
- `tests/local/AuthCaptchaTests`, `OtpTests`; feature `captcha_login.feature`.

## Bot-detection challenges are CAPTCHAs too

A Cloudflare "Just a moment..." interstitial, an Akamai or PerimeterX challenge, or a WAF block is the site deciding
that the client looks automated. The policy above applies unchanged: the framework does not spoof a user agent, patch
`navigator.webdriver`, use a stealth driver or route through a solver. When a run hits one, the failure line in the
console log shows the page title, and the fix is to run from a network and browser the site accepts (Jenkins on a
normal workstation, a self-hosted runner) or to ask the site owner for an allow-list, as a real project would.
