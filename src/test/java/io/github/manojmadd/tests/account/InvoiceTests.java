package io.github.manojmadd.tests.account;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.models.PaymentDetails;
import io.github.manojmadd.framework.data.models.PaymentMethod;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.account.InvoiceDetailPage;
import io.github.manojmadd.framework.pages.account.InvoicesPage;
import io.github.manojmadd.framework.pages.checkout.CartPage;
import io.github.manojmadd.framework.pages.checkout.CheckoutAddressStep;
import io.github.manojmadd.tests.base.BaseTest;
import io.github.manojmadd.tests.base.ShopFlows;
import org.testng.annotations.Test;

/** Invoices = the "order history / bills" screen of the healthcare mapping. */
public class InvoiceTests extends BaseTest {

  @Test(
      groups = {"regression", "account"},
      description = "A new customer has an empty invoice list")
  public void newCustomerHasNoInvoices() {
    ShopFlows.registerAndLogin();

    InvoicesPage invoices = new InvoicesPage().open();

    assertThat(invoices.invoiceNumbers()).isEmpty();
  }

  @Test(
      groups = {"regression", "account"},
      description = "Invoice detail shows the billing address and payment method used at checkout")
  public void invoiceDetailShowsAddressAndMethod() {
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addFirstInStockProduct(1);
    CheckoutAddressStep address =
        new CartPage().open().proceedToCheckout().proceed().houseNumber(user.houseNumber());
    // the postcode lookup rewrites street/city/state: the invoice must show what the form held
    String street = address.street();
    String city = address.city();
    String invoice =
        address.proceed().payAndConfirm(PaymentDetails.validFor(PaymentMethod.BANK_TRANSFER));

    InvoicesPage invoices = new InvoicesPage().open();
    assertThat(invoices.billingAddressOf(invoice)).contains(street);
    InvoiceDetailPage detail = invoices.openDetails(invoice);

    assertThat(detail.invoiceNumber()).isEqualTo(invoice);
    assertThat(detail.street()).isEqualTo(street);
    assertThat(detail.city()).isEqualTo(city);
    assertThat(detail.paymentMethod()).isEqualTo("Bank Transfer");
    assertThat(detail.isDownloadAvailable()).isTrue();
  }
}
