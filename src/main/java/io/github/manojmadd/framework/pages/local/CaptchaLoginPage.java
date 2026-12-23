package io.github.manojmadd.framework.pages.local;

import io.github.manojmadd.framework.components.CaptchaComponent;
import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.server.LocalDemoServer;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/** demo-app/captcha-login.html: email + password + canvas captcha, then OTP. */
public class CaptchaLoginPage extends BasePage {

  public static final String VALID_EMAIL = "patient@medicart.test";
  public static final String VALID_PASSWORD = "Patient@123";

  private static final By EMAIL = dataTest("email");
  private static final By PASSWORD = dataTest("password");
  private static final By SUBMIT = dataTest("login-submit");
  private static final By ERROR = dataTest("login-error");
  private static final By ATTEMPTS = dataTest("attempts-left");
  private static final By FORM = dataTest("login-form");
  private static final By TAB_REGISTER = dataTest("tab-register");

  /** Opens the page in the mode from config (local.mode=qa|prod). */
  public CaptchaLoginPage open() {
    return openInMode(ConfigManager.config().localMode());
  }

  public CaptchaLoginPage openInMode(String mode) {
    LocalDemoServer.ensureStarted();
    driver.get(ConfigManager.config().localBaseUrl() + "/captcha-login.html?mode=" + mode);
    find(FORM);
    return this;
  }

  public CaptchaComponent captcha() {
    return new CaptchaComponent();
  }

  public CaptchaLoginPage enterCredentials(String email, String password) {
    type(EMAIL, email);
    type(PASSWORD, password);
    return this;
  }

  public CaptchaLoginPage submit() {
    click(SUBMIT);
    return this;
  }

  /** Full happy path through the hook: returns the OTP step. */
  public OtpPage loginWithTestHook(String email, String password) {
    enterCredentials(email, password);
    captcha().solveViaTestHook();
    submit();
    return new OtpPage().waitForShown();
  }

  public String error() {
    WaitUtils.until(driver, d -> !text(ERROR).isBlank(), "Expected a login error");
    return text(ERROR);
  }

  public String attemptsLeft() {
    return text(ATTEMPTS);
  }

  public boolean isLocked() {
    return "true".equals(attribute(FORM, "data-locked"));
  }

  public boolean isSubmitEnabled() {
    return find(SUBMIT).isEnabled();
  }

  public RegisterWithMathCaptchaPage switchToRegister() {
    click(TAB_REGISTER);
    return new RegisterWithMathCaptchaPage().waitForShown();
  }
}
