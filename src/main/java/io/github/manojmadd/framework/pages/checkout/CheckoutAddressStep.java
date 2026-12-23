package io.github.manojmadd.framework.pages.checkout;

import io.github.manojmadd.framework.components.AddressLookup;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.Select;

/**
 * Checkout step 3: billing address, prefilled from the profile; proceed is disabled until valid.
 */
public class CheckoutAddressStep extends BasePage {

  private static final By COUNTRY = dataTest("country");
  private static final By POSTAL_CODE = dataTest("postal_code");
  private static final By HOUSE_NUMBER = dataTest("house_number");
  private static final By STREET = dataTest("street");
  private static final By CITY = dataTest("city");
  private static final By STATE = dataTest("state");
  private static final By PROCEED = dataTest("proceed-3");
  private String lastHouseNumber;

  public String street() {
    return find(STREET).getDomProperty("value");
  }

  public String city() {
    return find(CITY).getDomProperty("value");
  }

  public String postalCode() {
    return find(POSTAL_CODE).getDomProperty("value");
  }

  public String country() {
    return find(COUNTRY).getDomProperty("value");
  }

  public String state() {
    return find(STATE).getDomProperty("value");
  }

  public boolean isProceedEnabled() {
    return find(PROCEED).isEnabled();
  }

  public CheckoutAddressStep fill(
      String countryCode,
      String postalCode,
      String houseNumber,
      String street,
      String city,
      String state) {
    new Select(find(COUNTRY)).selectByValue(countryCode);
    type(POSTAL_CODE, postalCode);
    type(HOUSE_NUMBER, houseNumber);
    type(STREET, street);
    type(CITY, city);
    type(STATE, state);
    return this;
  }

  /** The profile carries no house number, so a registered customer only has to add that. */
  public CheckoutAddressStep houseNumber(String houseNumber) {
    lastHouseNumber = houseNumber;
    type(HOUSE_NUMBER, houseNumber);
    AddressLookup.waitForLookup(driver, STREET);
    return this;
  }

  public CheckoutPaymentStep proceed() {
    try {
      WaitUtils.until(
          driver, d -> find(PROCEED).isEnabled(), "Expected the address step to be valid");
    } catch (TimeoutException e) {
      // a late profile prefill can wipe the house number typed before it landed: type it again
      if (lastHouseNumber != null && find(HOUSE_NUMBER).getDomProperty("value").isBlank()) {
        houseNumber(lastHouseNumber);
        WaitUtils.until(
            driver, d -> find(PROCEED).isEnabled(), "Expected the address step to be valid");
      } else {
        throw e;
      }
    }
    click(PROCEED);
    WaitUtils.visible(driver, dataTest("payment-method"));
    return new CheckoutPaymentStep();
  }
}
