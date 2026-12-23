package io.github.manojmadd.framework.driver.options;

import io.github.manojmadd.framework.config.FrameworkConfig;
import io.github.manojmadd.framework.driver.BrowserType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Builds browser options from config. Kept apart from the factory so the same options serve local
 * drivers and RemoteWebDriver (Grid) alike.
 */
public final class OptionsFactory {

  private OptionsFactory() {}

  public static MutableCapabilities forBrowser(BrowserType browser, FrameworkConfig config) {
    String windowSize = config.windowWidth() + "," + config.windowHeight();
    return switch (browser) {
      case CHROME -> chromium(new ChromeOptions(), config, windowSize);
      case EDGE -> chromium(new EdgeOptions(), config, windowSize);
      case FIREFOX -> firefox(config);
    };
  }

  private static <T extends ChromiumOptions<T>> T chromium(
      T options, FrameworkConfig config, String windowSize) {
    options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
    options.addArguments(
        "--window-size=" + windowSize,
        "--disable-notifications",
        "--disable-infobars",
        "--no-first-run",
        "--disable-search-engine-choice-screen",
        "--lang=en-GB");
    if (config.headless()) {
      options.addArguments("--headless=new", "--disable-gpu");
    }
    // a fresh, isolated profile per driver: no personal logins, no extensions
    options.setExperimentalOption("excludeSwitches", List.of("enable-automation"));
    Map<String, Object> prefs = new HashMap<>();
    prefs.put("credentials_enable_service", false);
    prefs.put("profile.password_manager_enabled", false);
    prefs.put("profile.password_manager_leak_detection", false);
    prefs.put("download.prompt_for_download", false);
    prefs.put("download.default_directory", DownloadDir.path().toString());
    options.setExperimentalOption("prefs", prefs);
    return options;
  }

  private static FirefoxOptions firefox(FrameworkConfig config) {
    FirefoxOptions options = new FirefoxOptions();
    options.setPageLoadStrategy(PageLoadStrategy.NORMAL);
    options.addArguments("--width=" + config.windowWidth(), "--height=" + config.windowHeight());
    if (config.headless()) {
      options.addArguments("-headless");
    }
    options.addPreference("intl.accept_languages", "en-GB");
    options.addPreference("browser.download.folderList", 2);
    options.addPreference("browser.download.dir", DownloadDir.path().toString());
    options.addPreference("browser.download.useDownloadDir", true);
    options.addPreference(
        "browser.helperApps.neverAsk.saveToDisk",
        "application/pdf,text/csv,application/octet-stream,text/html");
    options.addPreference("pdfjs.disabled", true);
    return options;
  }
}
