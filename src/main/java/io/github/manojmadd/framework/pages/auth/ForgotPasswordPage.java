package io.github.manojmadd.framework.pages.auth;

import io.github.manojmadd.framework.pages.base.BasePage;
import org.openqa.selenium.By;

/** /auth/forgot-password: single email field. */
public class ForgotPasswordPage extends BasePage {

  private static final By FORM = dataTest("forgot-password-form");
  private static final By EMAIL = dataTest("email");
  private static final By SUBMIT = dataTest("forgot-password-submit");
  private static final By EMAIL_ERROR = dataTest("email-error");
  private static final By ALERT = By.cssSelector(".alert");

  public ForgotPasswordPage open() {
    open("/auth/forgot-password");
    find(FORM);
    return this;
  }

  public ForgotPasswordPage requestReset(String email) {
    if (!email.isEmpty()) {
      type(EMAIL, email);
    }
    click(SUBMIT);
    return this;
  }

  public String emailError() {
    return text(EMAIL_ERROR);
  }

  public boolean hasEmailError() {
    return isDisplayed(EMAIL_ERROR);
  }

  public String alertText() {
    return text(ALERT);
  }
}
