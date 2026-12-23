package io.github.manojmadd.framework.pages.auth;

import io.github.manojmadd.framework.components.Header;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

/** /auth/login: email + password form with validation messages. */
public class LoginPage extends BasePage {

  private static final By FORM = dataTest("login-form");
  private static final By EMAIL = dataTest("email");
  private static final By PASSWORD = dataTest("password");
  private static final By SUBMIT = dataTest("login-submit");
  private static final By REGISTER_LINK = dataTest("register-link");
  private static final By FORGOT_LINK = dataTest("forgot-password-link");
  private static final By LOGIN_ERROR = dataTest("login-error");
  private static final By EMAIL_ERROR = dataTest("email-error");
  private static final By PASSWORD_ERROR = dataTest("password-error");
  private static final By TITLE = By.cssSelector("h3");

  public LoginPage open() {
    open("/auth/login");
    find(FORM);
    return this;
  }

  public String title() {
    return text(TITLE);
  }

  public LoginPage enterEmail(String email) {
    type(EMAIL, email);
    return this;
  }

  public LoginPage enterPassword(String password) {
    type(PASSWORD, password);
    return this;
  }

  public LoginPage submit() {
    click(SUBMIT);
    return this;
  }

  /** Happy path: lands on the account page. */
  public AccountPage loginAs(String email, String password) {
    enterEmail(email).enterPassword(password).submit();
    try {
      return new AccountPage().waitForLoaded();
    } catch (org.openqa.selenium.TimeoutException e) {
      String error = isDisplayed(LOGIN_ERROR) ? loginError() : "(no login-error shown)";
      throw new AssertionError("Login did not reach /account. Login error: " + error, e);
    }
  }

  /** Negative path: stays on the login page and shows an error. */
  public LoginPage loginExpectingError(String email, String password) {
    enterEmail(email).enterPassword(password);
    // Angular removes the previous error on submit and re-renders it with the new response, so
    // the old element goes stale; wait for that before trusting the message on screen
    List<WebElement> previous = driver.findElements(LOGIN_ERROR);
    submit();
    if (!previous.isEmpty()) {
      WebElement old = previous.get(0);
      try {
        WaitUtils.until(
            driver,
            Duration.ofSeconds(5),
            d -> {
              try {
                old.isDisplayed();
                return false;
              } catch (StaleElementReferenceException e) {
                return true;
              }
            },
            "previous login error replaced");
      } catch (TimeoutException ignored) {
        // the component reused the element; the 5 s already covered the round trip
      }
    }
    find(LOGIN_ERROR);
    return this;
  }

  public boolean hasLoginError() {
    return isDisplayed(LOGIN_ERROR);
  }

  public String loginError() {
    return text(LOGIN_ERROR);
  }

  public String emailError() {
    return text(EMAIL_ERROR);
  }

  public String passwordError() {
    return text(PASSWORD_ERROR);
  }

  public boolean isEmailErrorVisible() {
    return isDisplayed(EMAIL_ERROR);
  }

  public boolean isPasswordErrorVisible() {
    return isDisplayed(PASSWORD_ERROR);
  }

  public void goToRegister() {
    click(REGISTER_LINK);
  }

  public void goToForgotPassword() {
    click(FORGOT_LINK);
  }

  public Header header() {
    return new Header();
  }
}
