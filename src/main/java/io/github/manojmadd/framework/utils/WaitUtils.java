package io.github.manojmadd.framework.utils;

import io.github.manojmadd.framework.config.ConfigManager;
import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * All waiting goes through here. Explicit waits only: every method polls for a condition and fails
 * with a message that says what was expected, which is the opposite of Thread.sleep.
 */
public final class WaitUtils {

  private static final Duration POLL = Duration.ofMillis(250);

  private WaitUtils() {}

  public static Duration defaultTimeout() {
    return Duration.ofSeconds(ConfigManager.config().explicitTimeoutSeconds());
  }

  public static WebDriverWait wait(WebDriver driver) {
    return wait(driver, defaultTimeout());
  }

  public static WebDriverWait wait(WebDriver driver, Duration timeout) {
    WebDriverWait wait = new WebDriverWait(driver, timeout, POLL);
    wait.ignoring(StaleElementReferenceException.class, NoSuchElementException.class);
    return wait;
  }

  public static WebElement visible(WebDriver driver, By locator) {
    return wait(driver)
        .withMessage("Expected " + locator + " to be visible")
        .until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  public static WebElement visible(WebDriver driver, By locator, Duration timeout) {
    return wait(driver, timeout)
        .withMessage("Expected " + locator + " to be visible")
        .until(ExpectedConditions.visibilityOfElementLocated(locator));
  }

  public static WebElement clickable(WebDriver driver, By locator) {
    return wait(driver)
        .withMessage("Expected " + locator + " to be clickable")
        .until(ExpectedConditions.elementToBeClickable(locator));
  }

  public static WebElement present(WebDriver driver, By locator) {
    return wait(driver)
        .withMessage("Expected " + locator + " to be present in the DOM")
        .until(ExpectedConditions.presenceOfElementLocated(locator));
  }

  public static List<WebElement> allVisible(WebDriver driver, By locator) {
    return wait(driver)
        .withMessage("Expected all " + locator + " to be visible")
        .until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
  }

  public static boolean invisible(WebDriver driver, By locator) {
    return wait(driver)
        .withMessage("Expected " + locator + " to disappear")
        .until(ExpectedConditions.invisibilityOfElementLocated(locator));
  }

  public static boolean urlContains(WebDriver driver, String fragment) {
    return wait(driver)
        .withMessage("Expected URL to contain '" + fragment + "'")
        .until(ExpectedConditions.urlContains(fragment));
  }

  public static boolean textPresent(WebDriver driver, By locator, String text) {
    return wait(driver)
        .withMessage("Expected " + locator + " to contain text '" + text + "'")
        .until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
  }

  /** Waits until the element count for the locator is at least {@code min}. */
  public static List<WebElement> atLeast(WebDriver driver, By locator, int min) {
    return wait(driver)
        .withMessage("Expected at least " + min + " of " + locator)
        .until(
            (ExpectedCondition<List<WebElement>>)
                d -> {
                  List<WebElement> found = d.findElements(locator);
                  return found.size() >= min ? found : null;
                });
  }

  public static <T> T until(
      WebDriver driver, Duration timeout, Function<WebDriver, T> condition, String message) {
    return wait(driver, timeout).withMessage(message).until(condition);
  }

  /** Generic hook for page-specific conditions. */
  public static <T> T until(WebDriver driver, Function<WebDriver, T> condition, String message) {
    return wait(driver).withMessage(message).until(condition);
  }

  /** Angular/SPA: waits until document.readyState is complete. */
  public static void documentReady(WebDriver driver) {
    new FluentWait<>(driver)
        .withTimeout(Duration.ofSeconds(ConfigManager.config().pageLoadTimeoutSeconds()))
        .pollingEvery(POLL)
        .withMessage("Expected document.readyState == complete")
        .until(d ->
            "complete"
                .equals(
                    ((org.openqa.selenium.JavascriptExecutor) d)
                        .executeScript("return document.readyState")));
  }
}
