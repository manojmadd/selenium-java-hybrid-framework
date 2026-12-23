package io.github.manojmadd.framework.pages.checkout;

import io.github.manojmadd.framework.data.models.PaymentDetails;
import io.github.manojmadd.framework.data.models.PaymentMethod;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

/**
 * Checkout step 4. Choose a method, fill its fields, "Check payment" validates and turns the button
 * into "Confirm", which places the order and prints the invoice number.
 */
public class CheckoutPaymentStep extends BasePage {

  private static final By METHOD = dataTest("payment-method");
  private static final By FINISH = dataTest("finish");
  private static final By SUCCESS = dataTest("payment-success-message");
  private static final By VALIDATION_ERRORS =
      By.cssSelector(".wizard-steps .alert-danger, .wizard-steps .help-block");
  private static final By ORDER_CONFIRMATION =
      By.xpath("//*[contains(normalize-space(),'Thanks for your order')]");

  public CheckoutPaymentStep chooseMethod(PaymentMethod method) {
    new Select(find(METHOD)).selectByValue(method.value());
    return this;
  }

  /** Types every field of the details into the input with the same data-test name. */
  public CheckoutPaymentStep fill(PaymentDetails details) {
    chooseMethod(details.method());
    for (Map.Entry<String, String> field : details.fields().entrySet()) {
      By locator = dataTest(field.getKey());
      if ("monthly_installments".equals(field.getKey())) {
        new Select(find(locator)).selectByValue(field.getValue());
      } else {
        type(locator, field.getValue());
        // validation runs on blur
        find(locator).sendKeys(org.openqa.selenium.Keys.TAB);
      }
    }
    return this;
  }

  public boolean isFinishEnabled() {
    return find(FINISH).isEnabled();
  }

  public String finishLabel() {
    return text(FINISH);
  }

  /** Client-side validation messages currently shown in the payment step. */
  public List<String> validationErrors() {
    return texts(VALIDATION_ERRORS).stream().filter(t -> !t.isBlank()).toList();
  }

  /** "Check payment": the gateway accepts or rejects the details. */
  public CheckoutPaymentStep checkPayment() {
    click(FINISH);
    WaitUtils.until(
        driver,
        d -> !d.findElements(SUCCESS).isEmpty() || !validationErrors().isEmpty(),
        "Expected the payment check to answer");
    return this;
  }

  public boolean isPaymentSuccessful() {
    return isDisplayed(SUCCESS);
  }

  public String paymentMessage() {
    return text(SUCCESS);
  }

  /** "Confirm": places the order. Returns the invoice number from the thank-you text. */
  public String confirmOrder() {
    WaitUtils.textPresent(driver, FINISH, "Confirm");
    click(FINISH);
    String message = text(ORDER_CONFIRMATION);
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("INV-\\d+").matcher(message);
    if (!m.find()) {
      throw new AssertionError("No invoice number in confirmation: " + message);
    }
    return m.group();
  }

  public String confirmationText() {
    return text(ORDER_CONFIRMATION);
  }

  /** Full happy path for a method with valid details. */
  public String payAndConfirm(PaymentDetails details) {
    fill(details).checkPayment();
    if (!isPaymentSuccessful()) {
      throw new AssertionError("Payment not accepted: " + validationErrors());
    }
    return confirmOrder();
  }
}
