package io.github.manojmadd.framework.components;

import io.github.manojmadd.framework.exceptions.CaptchaNotAutomatableException;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.reporting.StepLogger;
import org.openqa.selenium.By;

/**
 * The canvas captcha on the local login page. The policy: a captcha is answered only through a test
 * hook the application exposes on purpose in test environments (here the {@code data-captcha-token}
 * attribute in {@code ?mode=qa}). Without the hook the component refuses and the test skips with
 * the reason in the report; nothing here reads pixels or calls a solver.
 */
public class CaptchaComponent extends BasePage {

  private static final By FORM = dataTest("login-form");
  private static final By IMAGE = dataTest("captcha-image");
  private static final By ANSWER = dataTest("captcha-answer");
  private static final By REFRESH = dataTest("captcha-refresh");

  public boolean isShown() {
    return isDisplayed(IMAGE);
  }

  public boolean hasTestHook() {
    String token = attribute(FORM, "data-captcha-token");
    return token != null && !token.isBlank();
  }

  /** Reads the hook and fills the answer; throws when the page exposes none. */
  public CaptchaComponent solveViaTestHook() {
    if (!hasTestHook()) {
      throw new CaptchaNotAutomatableException(
          "The captcha exposes no test hook on this environment (mode=prod). "
              + "Automating a real CAPTCHA is out of scope by policy; run against ?mode=qa.");
    }
    String token = attribute(FORM, "data-captcha-token");
    StepLogger.info("Captcha answered through the test hook (" + token.length() + " chars)");
    type(ANSWER, token);
    return this;
  }

  public CaptchaComponent answer(String text) {
    type(ANSWER, text);
    return this;
  }

  public CaptchaComponent refresh() {
    String before = attribute(FORM, "data-captcha-token");
    click(REFRESH);
    if (before != null) {
      io.github.manojmadd.framework.utils.WaitUtils.until(
          driver,
          d -> !before.equals(attribute(FORM, "data-captcha-token")),
          "Expected a new captcha token after refresh");
    }
    return this;
  }

  public String currentToken() {
    return attribute(FORM, "data-captcha-token");
  }
}
