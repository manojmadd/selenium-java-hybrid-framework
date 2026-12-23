package io.github.manojmadd.framework.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** The few JavaScript escapes a UI framework legitimately needs, in one place and named. */
public final class JsUtils {

  private JsUtils() {}

  private static JavascriptExecutor js(WebDriver driver) {
    return (JavascriptExecutor) driver;
  }

  public static void scrollIntoView(WebDriver driver, WebElement element) {
    js(driver)
        .executeScript("arguments[0].scrollIntoView({block:'center', inline:'nearest'});", element);
  }

  public static void scrollToTop(WebDriver driver) {
    js(driver).executeScript("window.scrollTo(0, 0);");
  }

  public static void scrollToBottom(WebDriver driver) {
    js(driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
  }

  /** Debug aid for screenshots: a red outline around the element under test. */
  public static void highlight(WebDriver driver, WebElement element) {
    js(driver).executeScript("arguments[0].style.outline='3px solid #e11d48';", element);
  }

  /**
   * Sets a value the way a user would have, firing the input/change events frameworks listen for.
   */
  public static void setValue(WebDriver driver, WebElement input, String value) {
    js(driver)
        .executeScript(
            "arguments[0].value = arguments[1];"
                + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
            input,
            value);
  }

  public static String readyState(WebDriver driver) {
    return String.valueOf(js(driver).executeScript("return document.readyState;"));
  }

  public static Object localStorageItem(WebDriver driver, String key) {
    return js(driver).executeScript("return window.localStorage.getItem(arguments[0]);", key);
  }

  public static void clearStorage(WebDriver driver) {
    js(driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
  }
}
