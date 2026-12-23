package io.github.manojmadd.framework.utils;

import java.util.Optional;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Native browser alerts, confirms and prompts. */
public final class AlertUtils {

  private AlertUtils() {}

  public static Optional<Alert> present(WebDriver driver) {
    try {
      return Optional.of(driver.switchTo().alert());
    } catch (NoAlertPresentException e) {
      return Optional.empty();
    }
  }

  public static String acceptAndGetText(WebDriver driver) {
    Alert alert = WaitUtils.wait(driver).until(ExpectedConditions.alertIsPresent());
    String text = alert.getText();
    alert.accept();
    return text;
  }

  public static void dismiss(WebDriver driver) {
    WaitUtils.wait(driver).until(ExpectedConditions.alertIsPresent()).dismiss();
  }

  public static void answerPrompt(WebDriver driver, String answer) {
    Alert alert = WaitUtils.wait(driver).until(ExpectedConditions.alertIsPresent());
    alert.sendKeys(answer);
    alert.accept();
  }
}
