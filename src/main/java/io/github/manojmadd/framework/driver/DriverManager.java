package io.github.manojmadd.framework.driver;

import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per thread. TestNG runs methods in parallel on a thread pool; a static driver
 * would be shared and corrupted, a ThreadLocal gives each thread its own browser without passing
 * the driver through every page object constructor.
 */
public final class DriverManager {

  private static final Logger LOG = LogManager.getLogger(DriverManager.class);
  private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
  private static final ThreadLocal<BrowserType> BROWSER = new ThreadLocal<>();

  private DriverManager() {}

  /** Starts a driver for this thread using -Dbrowser (or the given override). */
  public static WebDriver start(String browserName) {
    if (DRIVER.get() != null) {
      throw new FrameworkException("A driver is already running on " + Thread.currentThread());
    }
    BrowserType browser = BrowserType.from(browserName);
    WebDriver driver = DriverFactory.create(browser, ConfigManager.config());
    DRIVER.set(driver);
    BROWSER.set(browser);
    return driver;
  }

  public static WebDriver getDriver() {
    WebDriver driver = DRIVER.get();
    if (driver == null) {
      throw new FrameworkException(
          "No driver on thread " + Thread.currentThread().getName() + ": call DriverManager.start");
    }
    return driver;
  }

  public static boolean hasDriver() {
    return DRIVER.get() != null;
  }

  public static BrowserType browser() {
    return BROWSER.get();
  }

  public static void quit() {
    WebDriver driver = DRIVER.get();
    if (driver != null) {
      try {
        driver.quit();
      } catch (RuntimeException e) {
        LOG.warn("Driver quit failed: {}", e.getMessage());
      } finally {
        DRIVER.remove();
        BROWSER.remove();
      }
    }
  }
}
