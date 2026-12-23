package io.github.manojmadd.framework.pages.base;

import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.driver.DriverManager;
import io.github.manojmadd.framework.reporting.StepLogger;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Parent of every page object and component. Owns the driver for the current thread and the safe
 * actions (wait, then act) so that page classes read as business steps and never call
 * driver.findElement directly. Locators are plain {@link By} fields: no PageFactory, no hidden
 * implicit waits, no stale proxies.
 */
public abstract class BasePage {

  protected final Logger log = LogManager.getLogger(getClass());
  protected final WebDriver driver;

  protected BasePage() {
    this.driver = DriverManager.getDriver();
  }

  /** Locator for Toolshop's data-test attributes, the most stable hook the app offers. */
  protected static By dataTest(String value) {
    return By.cssSelector("[data-test='" + value + "']");
  }

  protected static By dataTestStartsWith(String prefix) {
    return By.cssSelector("[data-test^='" + prefix + "']");
  }

  protected String baseUrl() {
    return ConfigManager.config().appBaseUrl();
  }

  protected void open(String path) {
    String url = baseUrl() + (path.startsWith("/") ? path : "/" + path);
    StepLogger.info("Open " + url);
    driver.get(url);
    WaitUtils.documentReady(driver);
  }

  protected WebElement find(By locator) {
    return WaitUtils.visible(driver, locator);
  }

  protected List<WebElement> findAll(By locator) {
    return driver.findElements(locator);
  }

  protected void click(By locator) {
    StepLogger.info("Click " + locator);
    try {
      WaitUtils.clickable(driver, locator).click();
    } catch (StaleElementReferenceException e) {
      log.debug("Stale element on click, retrying {}", locator);
      WaitUtils.clickable(driver, locator).click();
    }
  }

  protected void type(By locator, CharSequence text) {
    // never put a secret into the report
    String shown =
        locator.toString().toLowerCase().contains("password") ? "********" : text.toString();
    StepLogger.info("Type '" + shown + "' into " + locator);
    WebElement element = WaitUtils.visible(driver, locator);
    element.click();
    element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
    element.sendKeys(text);
  }

  protected void typeAndEnter(By locator, CharSequence text) {
    type(locator, text);
    driver.findElement(locator).sendKeys(Keys.ENTER);
  }

  /**
   * Replaces the value of a field whose framework fights clear(): Angular number inputs reset an
   * emptied field to their minimum, so clear-then-type produces "12" instead of "2". Select-all and
   * type replaces the value in a single input event.
   */
  protected void replaceValue(By locator, String value) {
    WebElement field = WaitUtils.clickable(driver, locator);
    field.click();
    field.sendKeys(Keys.chord(Keys.CONTROL, "a"), value, Keys.TAB);
    if (!value.equals(field.getDomProperty("value"))) {
      // select-all did not take (headless focus quirk): erase one character at a time
      String current = field.getDomProperty("value");
      for (int i = 0; i < current.length(); i++) {
        field.sendKeys(Keys.END, Keys.BACK_SPACE);
      }
      field.sendKeys(value, Keys.TAB);
    }
    StepLogger.info("Replace value of " + locator + " with " + value);
  }

  protected String text(By locator) {
    return WaitUtils.visible(driver, locator).getText().trim();
  }

  /**
   * Texts of all matching elements, re-read if the SPA re-renders the list mid-read (stale
   * element). Three attempts are plenty: after that the page is genuinely unstable.
   */
  protected List<String> texts(By locator) {
    StaleElementReferenceException last = null;
    for (int attempt = 0; attempt < 3; attempt++) {
      try {
        return driver.findElements(locator).stream().map(e -> e.getText().strip()).toList();
      } catch (StaleElementReferenceException e) {
        last = e;
        log.debug("Stale list on {}, attempt {}", locator, attempt + 1);
      }
    }
    throw last;
  }

  protected String attribute(By locator, String name) {
    return WaitUtils.present(driver, locator).getDomAttribute(name);
  }

  protected boolean isDisplayed(By locator) {
    List<WebElement> found = driver.findElements(locator);
    return !found.isEmpty() && found.get(0).isDisplayed();
  }

  protected void waitForInvisible(By locator) {
    WaitUtils.invisible(driver, locator);
  }

  protected void scrollIntoView(By locator) {
    WebElement element = WaitUtils.present(driver, locator);
    ((JavascriptExecutor) driver)
        .executeScript("arguments[0].scrollIntoView({block:'center'})", element);
  }

  public String currentUrl() {
    return driver.getCurrentUrl();
  }

  public String title() {
    return driver.getTitle();
  }
}
