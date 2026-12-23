package io.github.manojmadd.framework.utils;

import java.util.List;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/** Native select helpers; custom dropdowns are components, not utilities. */
public final class DropdownUtils {

  private DropdownUtils() {}

  public static void selectByValue(WebElement select, String value) {
    new Select(select).selectByValue(value);
  }

  public static void selectByVisibleText(WebElement select, String text) {
    new Select(select).selectByVisibleText(text);
  }

  public static String selectedText(WebElement select) {
    return new Select(select).getFirstSelectedOption().getText().strip();
  }

  public static String selectedValue(WebElement select) {
    return new Select(select).getFirstSelectedOption().getDomProperty("value");
  }

  public static List<String> optionValues(WebElement select) {
    return new Select(select).getOptions().stream().map(o -> o.getDomProperty("value")).toList();
  }

  public static List<String> optionTexts(WebElement select) {
    return new Select(select).getOptions().stream().map(o -> o.getText().strip()).toList();
  }
}
