package io.github.manojmadd.tests.local;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.exceptions.CaptchaNotAutomatableException;
import io.github.manojmadd.framework.pages.local.CaptchaLoginPage;
import io.github.manojmadd.framework.pages.local.OtpPage;
import io.github.manojmadd.framework.pages.local.RegisterWithMathCaptchaPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * CAPTCHA policy in executable form. Hooks exist in qa mode only; in prod mode the captcha tests
 * skip with the reason, they never try to beat the image. See docs/captcha-policy.md.
 */
public class AuthCaptchaTests extends BaseTest {

  @Test(
      groups = {"smoke", "regression", "captcha", "local"},
      description = "Login through the captcha test hook reaches the OTP step")
  public void captchaLoginViaTestHookReachesOtp() {
    CaptchaLoginPage login = new CaptchaLoginPage().open();
    skipUnlessHook(login);

    OtpPage otp =
        login.loginWithTestHook(CaptchaLoginPage.VALID_EMAIL, CaptchaLoginPage.VALID_PASSWORD);

    assertThat(otp.isShown()).isTrue();
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "A wrong captcha answer is rejected and a new image is served")
  public void wrongCaptchaAnswerIsRejected() {
    CaptchaLoginPage login = new CaptchaLoginPage().open();
    skipUnlessHook(login);
    String tokenBefore = login.captcha().currentToken();

    login.enterCredentials(CaptchaLoginPage.VALID_EMAIL, CaptchaLoginPage.VALID_PASSWORD);
    login.captcha().answer("WRONG");
    login.submit();

    assertThat(login.error()).contains("did not match");
    assertThat(login.captcha().currentToken()).as("captcha regenerated").isNotEqualTo(tokenBefore);
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "Refreshing the captcha produces a different challenge")
  public void refreshProducesNewChallenge() {
    CaptchaLoginPage login = new CaptchaLoginPage().open();
    skipUnlessHook(login);
    String before = login.captcha().currentToken();

    login.captcha().refresh();

    assertThat(login.captcha().currentToken()).isNotEqualTo(before).hasSize(5);
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "Three failed attempts lock the form for 60 seconds")
  public void threeFailuresLockTheForm() {
    CaptchaLoginPage login = new CaptchaLoginPage().open();
    skipUnlessHook(login);

    for (int i = 0; i < 3; i++) {
      login.enterCredentials(CaptchaLoginPage.VALID_EMAIL, "wrong-password");
      login.captcha().solveViaTestHook();
      login.submit();
    }

    assertThat(login.isLocked()).isTrue();
    assertThat(login.isSubmitEnabled()).isFalse();
    assertThat(login.error()).contains("Too many failed attempts");
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "Readable math challenge on registration is solved by parsing it")
  public void mathCaptchaIsSolvedByReadingIt() {
    RegisterWithMathCaptchaPage register = new CaptchaLoginPage().open().switchToRegister();

    register.fill("Asha Patient", "asha." + System.nanoTime() + "@medicart.test", "Patient@123");
    register.solveMathChallenge();
    register.submit();

    assertThat(register.success()).contains("Account created");
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "Wrong math answer is rejected and a new question is asked")
  public void wrongMathAnswerIsRejected() {
    RegisterWithMathCaptchaPage register = new CaptchaLoginPage().open().switchToRegister();

    register.fill("Asha Patient", "asha." + System.nanoTime() + "@medicart.test", "Patient@123");
    register.answerMath("999");
    register.submit();

    assertThat(register.error()).contains("quick check is wrong");
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description =
          "Policy: without a hook (prod mode) the captcha test skips, it does not try to solve the image")
  public void prodModeHasNoHookAndSkips() {
    CaptchaLoginPage login = new CaptchaLoginPage().openInMode("prod");

    assertThat(login.captcha().isShown()).isTrue();
    assertThat(login.captcha().hasTestHook()).isFalse();
    try {
      login.captcha().solveViaTestHook();
      throw new AssertionError("solveViaTestHook must refuse without a hook");
    } catch (CaptchaNotAutomatableException e) {
      assertThat(e.getMessage()).contains("out of scope by policy");
    }
  }

  private static void skipUnlessHook(CaptchaLoginPage login) {
    if (!login.captcha().hasTestHook()) {
      throw new SkipException(
          "Captcha has no test hook on this environment (local.mode=prod); not automatable by policy");
    }
  }
}
