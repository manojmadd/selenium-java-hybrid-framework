package io.github.manojmadd.tests.ledger;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.models.PaymentDetails;
import io.github.manojmadd.framework.data.models.PaymentMethod;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.db.TestLedger;
import io.github.manojmadd.framework.pages.account.InvoiceDetailPage;
import io.github.manojmadd.framework.pages.account.InvoicesPage;
import io.github.manojmadd.framework.pages.checkout.CartPage;
import io.github.manojmadd.framework.pages.checkout.CheckoutPaymentStep;
import io.github.manojmadd.tests.base.BaseTest;
import io.github.manojmadd.tests.base.ShopFlows;
import java.math.BigDecimal;
import java.nio.file.Files;
import org.testng.annotations.Test;

/**
 * JDBC reconciliation: what the test placed (recorded in SQLite at checkout) must equal what the
 * application shows afterwards. In a real project the ledger is the order database; here it is the
 * framework's own, which also proves the JDBC layer works without any external service.
 */
public class LedgerReconciliationTests extends BaseTest {

  @Test(
      groups = {"regression", "ledger"},
      description =
          "Order placed through the UI reconciles with the ledger row written at checkout")
  public void placedOrderReconcilesWithLedger() {
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addFirstInStockProduct(1);
    CartPage cart = new CartPage().open();
    BigDecimal total = cart.total();
    CheckoutPaymentStep payment =
        cart.proceedToCheckout().proceed().houseNumber(user.houseNumber()).proceed();
    String invoice = payment.payAndConfirm(PaymentDetails.validFor(PaymentMethod.CASH_ON_DELIVERY));
    TestLedger.recordOrder(invoice, total, PaymentMethod.CASH_ON_DELIVERY.label(), user.email());

    InvoiceDetailPage detail = new InvoicesPage().open().openDetails(invoice);

    TestLedger.LedgerOrder ledger = TestLedger.findOrder(invoice).orElseThrow();
    assertThat(detail.invoiceNumber()).isEqualTo(ledger.invoice());
    assertThat(detail.total()).isEqualByComparingTo(ledger.total());
    assertThat(detail.paymentMethod()).isEqualTo(ledger.paymentMethod());
    assertThat(Files.exists(TestLedger.file())).as("sqlite ledger file written").isTrue();
  }
}
