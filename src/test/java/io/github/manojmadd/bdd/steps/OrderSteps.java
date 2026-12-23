package io.github.manojmadd.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.manojmadd.bdd.ScenarioContext;
import io.github.manojmadd.framework.data.models.PaymentDetails;
import io.github.manojmadd.framework.data.models.PaymentMethod;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.account.InvoiceDetailPage;
import io.github.manojmadd.framework.pages.account.InvoicesPage;
import io.github.manojmadd.framework.pages.checkout.CartPage;
import io.github.manojmadd.framework.pages.checkout.CheckoutPaymentStep;
import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.framework.pages.shop.ProductDetailPage;
import java.math.BigDecimal;
import java.util.List;

public class OrderSteps {

  @Given("the customer has added the first in-stock product to the cart")
  public void addsFirstInStockProduct() {
    HomePage home = new HomePage().open();
    List<String> outOfStock = home.outOfStockProductNames();
    String name =
        home.productNames().stream().filter(n -> !outOfStock.contains(n)).findFirst().orElseThrow();
    ProductDetailPage product = home.openProduct(name);
    product.addToCart();
    product.toast().waitUntilGone();
    ScenarioContext.put("productName", name);
    ScenarioContext.put("unitPrice", BigDecimal.valueOf(product.unitPrice()).setScale(2));
  }

  @When("the customer opens the cart")
  public void opensCart() {
    ScenarioContext.put("cart", new CartPage().open());
  }

  @Then("the cart lists that product once at its unit price")
  public void cartListsProduct() {
    CartPage cart = ScenarioContext.get("cart");
    String name = ScenarioContext.get("productName");
    BigDecimal unit = ScenarioContext.get("unitPrice");
    assertThat(cart.productTitles()).containsExactly(name);
    assertThat(cart.unitPrice(name)).isEqualByComparingTo(unit);
    assertThat(cart.total()).isEqualByComparingTo(unit);
  }

  @When("the customer checks out paying by {string}")
  public void checksOutPayingBy(String method) {
    User user = ScenarioContext.get("user");
    CartPage cart = new CartPage().open();
    ScenarioContext.put("cartTotal", cart.total());
    CheckoutPaymentStep payment =
        cart.proceedToCheckout().proceed().houseNumber(user.houseNumber()).proceed();
    String invoice =
        payment.payAndConfirm(PaymentDetails.validFor(PaymentMethod.fromValue(method)));
    ScenarioContext.put("invoice", invoice);
  }

  @Then("an invoice number is issued")
  public void invoiceNumberIssued() {
    String invoice = ScenarioContext.get("invoice");
    assertThat(invoice).matches("INV-\\d{10}");
  }

  @Then("the invoice appears under My invoices with the cart total and payment method {string}")
  public void invoiceAppears(String methodLabel) {
    String invoice = ScenarioContext.get("invoice");
    BigDecimal total = ScenarioContext.get("cartTotal");
    InvoicesPage invoices = new InvoicesPage().open();
    assertThat(invoices.invoiceNumbers()).contains(invoice);
    InvoiceDetailPage detail = invoices.openDetails(invoice);
    assertThat(detail.total()).isEqualByComparingTo(total);
    assertThat(detail.paymentMethod()).isEqualTo(methodLabel);
  }
}
