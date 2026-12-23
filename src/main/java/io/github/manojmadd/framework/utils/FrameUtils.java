package io.github.manojmadd.framework.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** iframe switching with the wait built in, and a way back. */
public final class FrameUtils {

  private FrameUtils() {}

  public static void switchTo(WebDriver driver, By frameLocator) {
    WaitUtils.wait(driver).until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameLocator));
  }

  public static void switchToIndex(WebDriver driver, int index) {
    WaitUtils.wait(driver).until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(index));
  }

  public static void backToPage(WebDriver driver) {
    driver.switchTo().defaultContent();
  }

  public static void parent(WebDriver driver) {
    driver.switchTo().parentFrame();
  }
}
