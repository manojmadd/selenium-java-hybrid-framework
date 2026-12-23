package io.github.manojmadd.framework.pages.account;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

/** /account/invoices: table Invoice Number | Billing Address | Invoice Date | Total | Details. */
public class InvoicesPage extends BasePage {

  private static final By TITLE = dataTest("page-title");
  private static final By ROW = By.cssSelector("table tbody tr");
  private static final By INVOICE_NUMBER_CELL = By.cssSelector("table tbody tr td:first-child");
  private static final By HEADER = By.xpath("//table//th[normalize-space()='Invoice Number']");

  public InvoicesPage open() {
    open("/account/invoices");
    WaitUtils.textPresent(driver, TITLE, "Invoices");
    // the table header renders first and the rows arrive from the API; an empty list has no
    // message at all, so give the rows a short grace period before reading the list
    try {
      WaitUtils.until(
          driver, Duration.ofSeconds(5), d -> !d.findElements(ROW).isEmpty(), "invoice rows");
    } catch (TimeoutException e) {
      find(HEADER);
    }
    return this;
  }

  public List<String> invoiceNumbers() {
    return texts(INVOICE_NUMBER_CELL);
  }

  public String totalOf(String invoiceNumber) {
    return text(By.xpath(rowXpath(invoiceNumber) + "/td[4]"));
  }

  public String billingAddressOf(String invoiceNumber) {
    return text(By.xpath(rowXpath(invoiceNumber) + "/td[2]"));
  }

  public InvoiceDetailPage openDetails(String invoiceNumber) {
    click(By.xpath(rowXpath(invoiceNumber) + "//a[normalize-space()='Details']"));
    return new InvoiceDetailPage().waitForLoaded();
  }

  private static String rowXpath(String invoiceNumber) {
    return "//table//tr[td[1][normalize-space()='" + invoiceNumber + "']]";
  }
}
