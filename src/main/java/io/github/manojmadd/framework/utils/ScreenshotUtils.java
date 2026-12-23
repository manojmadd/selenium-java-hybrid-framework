package io.github.manojmadd.framework.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/** Screenshots for reports: to a file under target/screenshots, or base64 for embedding. */
public final class ScreenshotUtils {

  private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
  private static final Path DIR = Paths.get("target", "screenshots");
  private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

  private ScreenshotUtils() {}

  public static Path capture(WebDriver driver, String name) {
    try {
      Files.createDirectories(DIR);
      byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
      Path file = DIR.resolve(sanitize(name) + "-" + LocalDateTime.now().format(STAMP) + ".png");
      Files.write(file, png);
      return file;
    } catch (IOException | RuntimeException e) {
      LOG.warn("Screenshot '{}' failed: {}", name, e.getMessage());
      return null;
    }
  }

  public static String base64(WebDriver driver) {
    try {
      return Base64.getEncoder()
          .encodeToString(((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
    } catch (RuntimeException e) {
      LOG.warn("Base64 screenshot failed: {}", e.getMessage());
      return null;
    }
  }

  private static String sanitize(String name) {
    return name.replaceAll("[^A-Za-z0-9._-]", "_");
  }
}
