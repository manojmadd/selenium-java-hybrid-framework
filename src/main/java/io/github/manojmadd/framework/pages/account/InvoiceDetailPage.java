package io.github.manojmadd.framework.pages.account;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.PriceUtils;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;

/** /account/invoices/{id}: read-only inputs for the header plus a line table. */
public class InvoiceDetailPage extends BasePage {

  private static final By INVOICE_NUMBER = dataTest("invoice-number");
  private static final By INVOICE_DATE = dataTest("invoice-date");
  private static final By TOTAL = dataTest("total");
  private static final By PAYMENT_METHOD = dataTest("payment-method");
  private static final By STREET = dataTest("street");
  private static final By CITY = dataTest("city");
  private static final By DOWNLOAD = dataTest("download-invoice");
  private static final By LINE_ROW = By.cssSelector("table tbody tr");

  public InvoiceDetailPage waitForLoaded() {
    WaitUtils.until(
        driver,
        d -> {
          var fields = d.findElements(INVOICE_NUMBER);
          return !fields.isEmpty() && !fields.get(0).getDomProperty("value").isBlank();
        },
        "Expected the invoice detail to load");
    return this;
  }

  public String invoiceNumber() {
    return value(INVOICE_NUMBER);
  }

  public String invoiceDate() {
    return value(INVOICE_DATE);
  }

  public BigDecimal total() {
    return PriceUtils.parse(value(TOTAL));
  }

  public String paymentMethod() {
    return value(PAYMENT_METHOD);
  }

  public String street() {
    return value(STREET);
  }

  public String city() {
    return value(CITY);
  }

  public int lineCount() {
    return findAll(LINE_ROW).size();
  }

  /** Column 4 of each line: quantity x price. */
  public List<BigDecimal> lineTotals() {
    return texts(By.cssSelector("table tbody tr td:nth-child(4)")).stream()
        .map(PriceUtils::parse)
        .toList();
  }

  public boolean isDownloadAvailable() {
    return isDisplayed(DOWNLOAD);
  }

  private String value(By locator) {
    return find(locator).getDomProperty("value").trim();
  }
}
