package io.github.manojmadd.framework.utils;

import java.nio.file.Path;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebElement;

/** File inputs, local or on a Grid node (the detector ships the file to the node). */
public final class UploadUtils {

  private UploadUtils() {}

  public static void attach(WebDriver driver, By fileInput, Path file) {
    WebElement input = WaitUtils.present(driver, fileInput);
    if (input instanceof RemoteWebElement remote) {
      remote.setFileDetector(new LocalFileDetector());
    }
    input.sendKeys(file.toAbsolutePath().toString());
  }
}
