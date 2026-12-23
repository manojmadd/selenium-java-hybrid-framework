package io.github.manojmadd.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.PaymentDetails;
import io.github.manojmadd.framework.data.models.PaymentMethod;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.account.InvoiceDetailPage;
import io.github.manojmadd.framework.pages.account.InvoicesPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;
import io.github.manojmadd.framework.pages.checkout.CartPage;
import io.github.manojmadd.framework.pages.checkout.CheckoutAddressStep;
import io.github.manojmadd.framework.pages.checkout.CheckoutLoginStep;
import io.github.manojmadd.framework.pages.checkout.CheckoutPaymentStep;
import io.github.manojmadd.tests.base.BaseTest;
import io.github.manojmadd.tests.base.ShopFlows;
import java.math.BigDecimal;
import org.testng.annotations.Test;

/** The order journey end to end: cart -> sign in -> address -> payment -> invoice. */
public class CheckoutTests extends BaseTest {

  @Test(
      groups = {"smoke", "regression", "checkout"},
      description =
          "Signed-in customer completes an order with cash on delivery and gets an invoice number")
  public void signedInCustomerCanOrderWithCashOnDelivery() {
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addFirstInStockProduct(1);
    CartPage cart = new CartPage().open();
    BigDecimal total = cart.total();

    CheckoutLoginStep login = cart.proceedToCheckout();
    assertThat(login.isAlreadyLoggedIn()).as("greeting for signed-in customer").isTrue();
    assertThat(login.greeting()).contains(user.firstName());
    CheckoutAddressStep address = login.proceed();
    assertThat(address.street()).isEqualTo(user.street());
    assertThat(address.postalCode()).isEqualTo(user.postalCode());
    CheckoutPaymentStep payment = address.houseNumber(user.houseNumber()).proceed();

    String invoice = payment.payAndConfirm(PaymentDetails.validFor(PaymentMethod.CASH_ON_DELIVERY));

    assertThat(invoice).matches("INV-\\d{10}");
    InvoicesPage invoices = new InvoicesPage().open();
    assertThat(invoices.invoiceNumbers()).contains(invoice);
    InvoiceDetailPage detail = invoices.openDetails(invoice);
    assertThat(detail.total()).isEqualByComparingTo(total);
    assertThat(detail.paymentMethod()).isEqualTo("Cash on Delivery");
    assertThat(detail.lineCount()).isEqualTo(1);
  }

  @Test(
      groups = {"regression", "checkout"},
      description = "Customer can sign in inside the checkout wizard")
  public void customerCanSignInDuringCheckout() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user);
    ShopFlows.addFirstInStockProduct(1);

    CheckoutLoginStep login = new CartPage().open().proceedToCheckout();
    assertThat(login.isAlreadyLoggedIn()).as("wizard shows its login form").isFalse();
    login.loginAs(user.email(), user.password());

    assertThat(login.isAlreadyLoggedIn()).isTrue();
    assertThat(login.proceed().street()).isEqualTo(user.street());
  }

  @Test(
      groups = {"regression", "checkout"},
      description = "Address step stays disabled until the house number is filled")
  public void addressStepRequiresHouseNumber() {
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addFirstInStockProduct(1);
    CheckoutAddressStep address = new CartPage().open().proceedToCheckout().proceed();

    assertThat(address.isProceedEnabled()).as("proceed before house number").isFalse();
    address.houseNumber(user.houseNumber());
    assertThat(address.isProceedEnabled()).as("proceed after house number").isTrue();
  }

  @Test(
      groups = {"regression", "checkout"},
      description = "Buy now pay later needs an installment plan before payment can be checked")
  public void buyNowPayLaterRequiresInstallments() {
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addFirstInStockProduct(1);
    CheckoutPaymentStep payment =
        new CartPage()
            .open()
            .proceedToCheckout()
            .proceed()
            .houseNumber(user.houseNumber())
            .proceed();

    payment.chooseMethod(PaymentMethod.BUY_NOW_PAY_LATER);
    assertThat(payment.isFinishEnabled()).as("finish without installments").isFalse();

    payment.fill(PaymentDetails.validFor(PaymentMethod.BUY_NOW_PAY_LATER));
    assertThat(payment.isFinishEnabled()).as("finish with 6 installments").isTrue();
  }

  @Test(
      groups = {"regression", "checkout"},
      description = "Order total on the invoice equals the cart total for a multi-line order")
  public void invoiceTotalMatchesMultiLineCart() {
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addDistinctProducts(2);
    CartPage cart = new CartPage().open();
    cart.setQuantity(cart.productTitles().get(0), 2);
    BigDecimal total = cart.total();

    String invoice =
        cart.proceedToCheckout()
            .proceed()
            .houseNumber(user.houseNumber())
            .proceed()
            .payAndConfirm(PaymentDetails.validFor(PaymentMethod.CREDIT_CARD));

    InvoiceDetailPage detail = new InvoicesPage().open().openDetails(invoice);
    assertThat(detail.total()).isEqualByComparingTo(total);
    assertThat(detail.lineCount()).isEqualTo(2);
    assertThat(io.github.manojmadd.framework.utils.PriceUtils.sum(detail.lineTotals()))
        .isEqualByComparingTo(total);
  }
}
