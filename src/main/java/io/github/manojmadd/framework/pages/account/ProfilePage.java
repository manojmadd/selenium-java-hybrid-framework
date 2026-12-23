package io.github.manojmadd.framework.pages.account;

import io.github.manojmadd.framework.components.Header;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/** /account/profile: personal details form + change password form. */
public class ProfilePage extends BasePage {

  private static final By TITLE = dataTest("page-title");
  private static final By FIRST_NAME = dataTest("first-name");
  private static final By LAST_NAME = dataTest("last-name");
  private static final By EMAIL = dataTest("email");
  private static final By PHONE = dataTest("phone");
  private static final By STREET = dataTest("street");
  private static final By POSTAL_CODE = dataTest("postal_code");
  private static final By CITY = dataTest("city");
  private static final By STATE = dataTest("state");
  private static final By COUNTRY = dataTest("country");
  private static final By UPDATE = dataTest("update-profile-submit");
  private static final By CURRENT_PASSWORD = dataTest("current-password");
  private static final By NEW_PASSWORD = dataTest("new-password");
  private static final By NEW_PASSWORD_CONFIRM = dataTest("new-password-confirm");
  private static final By CHANGE_PASSWORD = dataTest("change-password-submit");
  private static final By ALERT = By.cssSelector(".alert");

  public ProfilePage open() {
    open("/account/profile");
    WaitUtils.textPresent(driver, TITLE, "Profile");
    // the form is populated from an API call after the title renders
    WaitUtils.until(
        driver,
        d -> !d.findElement(EMAIL).getDomProperty("value").isEmpty(),
        "Expected profile form populated");
    return this;
  }

  public String firstName() {
    return find(FIRST_NAME).getDomProperty("value");
  }

  public String lastName() {
    return find(LAST_NAME).getDomProperty("value");
  }

  public String email() {
    return find(EMAIL).getDomProperty("value");
  }

  public String phone() {
    return find(PHONE).getDomProperty("value");
  }

  public ProfilePage updatePhone(String phone) {
    type(PHONE, phone);
    scrollIntoView(UPDATE);
    click(UPDATE);
    find(ALERT);
    return this;
  }

  public ProfilePage changePassword(String current, String next) {
    type(CURRENT_PASSWORD, current);
    type(NEW_PASSWORD, next);
    type(NEW_PASSWORD_CONFIRM, next);
    scrollIntoView(CHANGE_PASSWORD);
    click(CHANGE_PASSWORD);
    find(ALERT);
    return this;
  }

  public Header header() {
    return new Header();
  }

  public String alertText() {
    return text(ALERT);
  }
}
