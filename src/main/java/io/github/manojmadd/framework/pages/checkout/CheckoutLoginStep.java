package io.github.manojmadd.framework.pages.checkout;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/**
 * Checkout step 2: sign in, or continue as guest. For a signed-in customer the step only shows a
 * greeting and the proceed button.
 */
public class CheckoutLoginStep extends BasePage {

  private static final By EMAIL = dataTest("email");
  private static final By PASSWORD = dataTest("password");
  private static final By LOGIN_SUBMIT = dataTest("login-submit");
  private static final By GUEST_EMAIL = dataTest("guest-email");
  private static final By GUEST_FIRST_NAME = dataTest("guest-first-name");
  private static final By GUEST_LAST_NAME = dataTest("guest-last-name");
  private static final By GUEST_SUBMIT = dataTest("guest-submit");
  private static final By PROCEED = dataTest("proceed-2");
  private static final By GREETING =
      By.xpath("//*[contains(normalize-space(),'you are already logged in')]");

  public boolean isAlreadyLoggedIn() {
    return isDisplayed(GREETING);
  }

  public String greeting() {
    return text(GREETING);
  }

  public CheckoutLoginStep loginAs(String email, String password) {
    type(EMAIL, email);
    type(PASSWORD, password);
    click(LOGIN_SUBMIT);
    find(PROCEED);
    return this;
  }

  public CheckoutLoginStep continueAsGuest(String email, String firstName, String lastName) {
    type(GUEST_EMAIL, email);
    type(GUEST_FIRST_NAME, firstName);
    type(GUEST_LAST_NAME, lastName);
    click(GUEST_SUBMIT);
    find(PROCEED);
    return this;
  }

  public CheckoutAddressStep proceed() {
    boolean signedIn = isAlreadyLoggedIn();
    click(PROCEED);
    WaitUtils.visible(driver, dataTest("proceed-3"));
    if (signedIn) {
      // the profile address is patched into the form after the step renders; typing before
      // that lands gets overwritten
      try {
        WaitUtils.until(
            driver,
            java.time.Duration.ofSeconds(5),
            d -> !d.findElement(dataTest("street")).getDomProperty("value").isBlank(),
            "profile address prefill");
      } catch (org.openqa.selenium.TimeoutException ignored) {
        // profile without an address: the customer fills the form by hand
      }
    }
    return new CheckoutAddressStep();
  }
}
