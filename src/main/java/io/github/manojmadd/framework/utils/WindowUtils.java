package io.github.manojmadd.framework.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WindowType;

/** Tabs and windows: open, switch by title or url fragment, close the rest. */
public final class WindowUtils {

  private WindowUtils() {}

  public static String openNewTab(WebDriver driver, String url) {
    String original = driver.getWindowHandle();
    driver.switchTo().newWindow(WindowType.TAB);
    driver.get(url);
    return original;
  }

  public static void switchToWindowWithUrl(WebDriver driver, String urlPart) {
    WaitUtils.until(driver, d -> d.getWindowHandles().size() > 1, "Expected a second window");
    for (String handle : driver.getWindowHandles()) {
      driver.switchTo().window(handle);
      if (driver.getCurrentUrl().contains(urlPart)) {
        return;
      }
    }
    throw new IllegalStateException("No window with url containing " + urlPart);
  }

  public static void switchToWindowWithTitle(WebDriver driver, String titlePart) {
    for (String handle : driver.getWindowHandles()) {
      driver.switchTo().window(handle);
      if (driver.getTitle().contains(titlePart)) {
        return;
      }
    }
    throw new IllegalStateException("No window with title containing " + titlePart);
  }

  /** Closes every other window and returns to {@code keep}. */
  public static void closeOthers(WebDriver driver, String keep) {
    Set<String> handles = driver.getWindowHandles();
    List<String> others = new ArrayList<>(handles);
    others.remove(keep);
    for (String handle : others) {
      driver.switchTo().window(handle);
      driver.close();
    }
    driver.switchTo().window(keep);
  }
}
