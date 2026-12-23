package io.github.manojmadd.framework.driver;

import io.github.manojmadd.framework.config.FrameworkConfig;
import io.github.manojmadd.framework.driver.options.OptionsFactory;
import io.github.manojmadd.framework.exceptions.FrameworkException;
import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates WebDriver instances. Local drivers rely on Selenium Manager (bundled with Selenium 4) to
 * download the matching driver binary, so nothing is checked in and nothing is installed by hand.
 * With -Dgrid=true the same options go to a RemoteWebDriver on the Grid hub.
 */
public final class DriverFactory {

  private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

  private DriverFactory() {}

  public static WebDriver create(BrowserType browser, FrameworkConfig config) {
    MutableCapabilities options = OptionsFactory.forBrowser(browser, config);
    WebDriver driver = config.grid() ? remote(options, config) : local(browser, options);
    driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.pageLoadTimeoutSeconds()));
    driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
    // implicit wait stays at zero on purpose: explicit waits only (see BasePage / WaitUtils)
    driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    // --window-size is advisory (Edge headless ignores it); set the viewport explicitly so the
    // responsive navbar never collapses into a hamburger on one browser only
    try {
      driver.manage().window().setSize(new Dimension(config.windowWidth(), config.windowHeight()));
    } catch (WebDriverException e) {
      // Edge headless answers "Browser window not found" to setWindowRect; --window-size applied
      LOG.debug("setSize not supported on {}: {}", browser, e.getMessage().split("\\n")[0]);
    }
    LOG.info(
        "Started {} ({}headless{}) on thread {}",
        browser,
        config.headless() ? "" : "not ",
        config.grid() ? ", grid " + config.gridUrl() : "",
        Thread.currentThread().getName());
    return driver;
  }

  private static WebDriver local(BrowserType browser, MutableCapabilities options) {
    return switch (browser) {
      case CHROME -> new ChromeDriver((ChromeOptions) options);
      case EDGE -> new EdgeDriver((EdgeOptions) options);
      case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
    };
  }

  private static WebDriver remote(MutableCapabilities options, FrameworkConfig config) {
    try {
      return new RemoteWebDriver(URI.create(config.gridUrl()).toURL(), options);
    } catch (MalformedURLException e) {
      throw new FrameworkException("Invalid grid.url: " + config.gridUrl(), e);
    }
  }
}
