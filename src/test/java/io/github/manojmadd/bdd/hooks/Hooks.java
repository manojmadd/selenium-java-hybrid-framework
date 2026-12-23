package io.github.manojmadd.bdd.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.manojmadd.bdd.ScenarioContext;
import io.github.manojmadd.framework.config.ConfigManager;
import io.github.manojmadd.framework.driver.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** One browser per scenario; a screenshot lands in the Cucumber report when a scenario fails. */
public class Hooks {

  private static final Logger LOG = LogManager.getLogger(Hooks.class);

  @Before(order = 0)
  public void startBrowser(Scenario scenario) {
    LOG.info("==> Scenario '{}'", scenario.getName());
    DriverManager.start(ConfigManager.config().browser());
  }

  @After(order = 0)
  public void stopBrowser(Scenario scenario) {
    try {
      if (scenario.isFailed() && DriverManager.hasDriver()) {
        byte[] png =
            ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
        scenario.attach(png, "image/png", "failure-" + scenario.getName());
        scenario.attach(DriverManager.getDriver().getCurrentUrl(), "text/plain", "url");
      }
    } finally {
      DriverManager.quit();
      ScenarioContext.clear();
      LOG.info("<== Scenario '{}' {}", scenario.getName(), scenario.getStatus());
    }
  }
}
