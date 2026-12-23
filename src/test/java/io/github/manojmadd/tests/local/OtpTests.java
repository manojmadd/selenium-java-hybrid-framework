package io.github.manojmadd.tests.local;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.local.CaptchaLoginPage;
import io.github.manojmadd.framework.pages.local.OtpPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.SkipException;
import org.testng.annotations.Test;

/** The OTP step: fixed 123456 in qa mode, a real code nobody can read in prod mode. */
public class OtpTests extends BaseTest {

  private OtpPage reachOtp() {
    CaptchaLoginPage login = new CaptchaLoginPage().open();
    if (!login.captcha().hasTestHook()) {
      throw new SkipException("No captcha hook: OTP cannot be reached on this environment");
    }
    return login.loginWithTestHook(CaptchaLoginPage.VALID_EMAIL, CaptchaLoginPage.VALID_PASSWORD);
  }

  @Test(
      groups = {"smoke", "regression", "captcha", "local"},
      description = "The documented test OTP signs the patient in")
  public void testOtpSignsIn() {
    OtpPage otp = reachOtp();

    String welcome = otp.enterTestOtp();

    assertThat(welcome).isEqualTo("Welcome back, " + CaptchaLoginPage.VALID_EMAIL);
    assertThat(otp.isSignedIn()).isTrue();
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "A wrong OTP is rejected with attempts left")
  public void wrongOtpIsRejected() {
    OtpPage otp = reachOtp();

    otp.enter("000000");

    assertThat(otp.error()).contains("Invalid code").contains("2 attempts left");
    assertThat(otp.isSignedIn()).isFalse();
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "A malformed OTP is rejected before it is checked")
  public void malformedOtpIsRejected() {
    OtpPage otp = reachOtp();

    otp.enter("12ab");

    assertThat(otp.error()).isEqualTo("Enter the 6-digit code.");
  }

  @Test(
      groups = {"regression", "captcha", "local"},
      description = "Three wrong OTPs send the user back to the login form")
  public void threeWrongOtpsReturnToLogin() {
    OtpPage otp = reachOtp();

    otp.enter("000001").enter("000002").enter("000003");

    assertThat(otp.isShown()).isFalse();
    assertThat(new CaptchaLoginPage().error()).contains("Too many wrong codes");
  }
}
