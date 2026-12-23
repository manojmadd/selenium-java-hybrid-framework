package io.github.manojmadd.framework.components;

import io.github.manojmadd.framework.utils.WaitUtils;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

/**
 * Toolshop address forms call GET /postcode-lookup once country, postal code and house number are
 * all filled, and patch street, city and state with the answer about a second later. Anything typed
 * into those three fields before the answer lands is overwritten, so every address form waits here
 * after the house number.
 */
public final class AddressLookup {

  private static final Duration LOOKUP_WINDOW = Duration.ofSeconds(4);

  private AddressLookup() {}

  /** Waits until the street field changes from its current value, or the lookup window passes. */
  public static void waitForLookup(WebDriver driver, By streetField) {
    String before = driver.findElement(streetField).getDomProperty("value");
    try {
      WaitUtils.until(
          driver,
          LOOKUP_WINDOW,
          d -> {
            String now = d.findElement(streetField).getDomProperty("value");
            return now != null && !now.isBlank() && !now.equals(before);
          },
          "postcode lookup to fill the street");
    } catch (TimeoutException ignored) {
      // no lookup result for this postcode: the form keeps what was typed
    }
  }
}
