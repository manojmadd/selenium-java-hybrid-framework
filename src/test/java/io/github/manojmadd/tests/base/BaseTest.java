package io.github.manojmadd.tests.base;

import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.config.FrameworkConfig;
import io.github.manojmadd.framework.driver.DriverManager;
import java.lang.reflect.Method;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * One browser per test method, started before and quit after, on the current thread. The browser
 * comes from the suite XML parameter when present (cross-browser suites) and from -Dbrowser
 * otherwise, so the same test class runs on Chrome, Edge and Firefox without changes.
 */
public abstract class BaseTest {

  protected final Logger log = LogManager.getLogger(getClass());
  protected final FrameworkConfig config = ConfigManager.config();

  @BeforeSuite(alwaysRun = true)
  public void logRunContext() {
    log.info(
        "Run context: env={} target={} baseUrl={} browser={} headless={} grid={}",
        ConfigManager.environment(),
        ConfigManager.target(),
        config.appBaseUrl(),
        config.browser(),
        config.headless(),
        config.grid());
  }

  @Parameters({"browser"})
  @BeforeMethod(alwaysRun = true)
  public void startDriver(@Optional String browser, Method method) {
    String chosen = browser == null || browser.isBlank() ? config.browser() : browser;
    log.info("==> {}.{} on {}", getClass().getSimpleName(), method.getName(), chosen);
    DriverManager.start(chosen);
  }

  @AfterMethod(alwaysRun = true)
  public void quitDriver(Method method) {
    log.info("<== {}.{}", getClass().getSimpleName(), method.getName());
    DriverManager.quit();
  }

  protected WebDriver driver() {
    return DriverManager.getDriver();
  }
}
