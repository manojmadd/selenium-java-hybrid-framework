package io.github.manojmadd.framework.pages.local;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/** The OTP step of the local login. In qa mode the code is fixed to 123456 by the page. */
public class OtpPage extends BasePage {

  public static final String TEST_OTP = "123456";

  private static final By SECTION = dataTest("otp-section");
  private static final By OTP = dataTest("otp");
  private static final By SUBMIT = dataTest("otp-submit");
  private static final By RESEND = dataTest("otp-resend");
  private static final By ERROR = dataTest("otp-error");
  private static final By WELCOME = dataTest("welcome");

  public OtpPage waitForShown() {
    WaitUtils.visible(driver, SECTION);
    return this;
  }

  public boolean isShown() {
    return isDisplayed(SECTION);
  }

  public OtpPage enter(String code) {
    type(OTP, code);
    click(SUBMIT);
    return this;
  }

  /** The documented test code; only meaningful in qa mode. */
  public String enterTestOtp() {
    enter(TEST_OTP);
    WaitUtils.visible(driver, WELCOME);
    return text(WELCOME);
  }

  public String error() {
    WaitUtils.until(driver, d -> !text(ERROR).isBlank(), "Expected an OTP error");
    return text(ERROR);
  }

  public OtpPage resend() {
    click(RESEND);
    return this;
  }

  public boolean isSignedIn() {
    return isDisplayed(WELCOME);
  }
}
