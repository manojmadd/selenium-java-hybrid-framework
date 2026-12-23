package io.github.manojmadd.framework.components;

import io.github.manojmadd.framework.pages.base.BasePage;
import org.openqa.selenium.By;

/** ngx-toastr notifications ("Product added to shopping cart."). */
public class Toast extends BasePage {

  private static final By MESSAGE =
      By.cssSelector("#toast-container .toast-message, [role='alertdialog'] .toast-message");

  public String message() {
    return text(MESSAGE);
  }

  public boolean isVisible() {
    return isDisplayed(MESSAGE);
  }

  public void waitUntilGone() {
    waitForInvisible(MESSAGE);
  }
}
