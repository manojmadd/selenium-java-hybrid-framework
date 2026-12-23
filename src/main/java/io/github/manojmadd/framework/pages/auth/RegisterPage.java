package io.github.manojmadd.framework.pages.auth;

import io.github.manojmadd.framework.components.AddressLookup;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/** /auth/register: 12 fields, each with its own <field>-error message. */
public class RegisterPage extends BasePage {

  private static final By FORM = dataTest("register-form");
  private static final By FIRST_NAME = dataTest("first-name");
  private static final By LAST_NAME = dataTest("last-name");
  private static final By DOB = dataTest("dob");
  private static final By COUNTRY = dataTest("country");
  private static final By POSTAL_CODE = dataTest("postal_code");
  private static final By HOUSE_NUMBER = dataTest("house_number");
  private static final By STREET = dataTest("street");
  private static final By CITY = dataTest("city");
  private static final By STATE = dataTest("state");
  private static final By PHONE = dataTest("phone");
  private static final By EMAIL = dataTest("email");
  private static final By PASSWORD = dataTest("password");
  private static final By SUBMIT = dataTest("register-submit");
  private static final By REGISTER_ERROR = dataTest("register-error");

  public RegisterPage open() {
    open("/auth/register");
    find(FORM);
    return this;
  }

  public RegisterPage fill(User user) {
    type(FIRST_NAME, user.firstName());
    type(LAST_NAME, user.lastName());
    type(DOB, user.dateOfBirth());
    // country + postal code + house number trigger the shop's postcode lookup, which fills
    // street, city and state about a second later; let it finish, then type our own values
    new Select(find(COUNTRY)).selectByValue(user.countryCode());
    type(POSTAL_CODE, user.postalCode());
    type(HOUSE_NUMBER, user.houseNumber());
    AddressLookup.waitForLookup(driver, STREET);
    type(STREET, user.street());
    type(CITY, user.city());
    type(STATE, user.state());
    type(PHONE, user.phone());
    type(EMAIL, user.email());
    type(PASSWORD, user.password());
    return this;
  }

  public RegisterPage submit() {
    scrollIntoView(SUBMIT);
    click(SUBMIT);
    return this;
  }

  /** Happy path: Toolshop redirects to the login page after a successful registration. */
  public LoginPage register(User user) {
    fill(user).submit();
    try {
      WaitUtils.urlContains(driver, "/auth/login");
    } catch (org.openqa.selenium.TimeoutException e) {
      throw new AssertionError(
          "Registration did not redirect to login. Visible errors: " + visibleErrors(), e);
    }
    return new LoginPage();
  }

  public String visibleErrors() {
    return texts(By.cssSelector("[data-test$='-error'], [data-test='register-error']")).toString();
  }

  /** Error message for a field, by its data-test name (first-name, dob, email, password ...). */
  public String errorFor(String field) {
    return text(dataTest(field + "-error"));
  }

  public boolean hasErrorFor(String field) {
    return isDisplayed(dataTest(field + "-error"));
  }

  public String registerError() {
    return text(REGISTER_ERROR);
  }

  public boolean isStillOnRegisterPage() {
    return currentUrl().contains("/auth/register");
  }
}
