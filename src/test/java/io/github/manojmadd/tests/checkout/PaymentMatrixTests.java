package io.github.manojmadd.tests.checkout;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.models.PaymentDetails;
import io.github.manojmadd.framework.data.models.PaymentMethod;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.checkout.CartPage;
import io.github.manojmadd.framework.pages.checkout.CheckoutPaymentStep;
import io.github.manojmadd.framework.utils.ExcelUtils;
import io.github.manojmadd.tests.base.BaseTest;
import io.github.manojmadd.tests.base.ShopFlows;
import java.util.LinkedHashMap;
import java.util.Map;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Data-driven: one execution per row of testdata/payment_matrix.xlsx (sheet "payments"). Rows with
 * expect=success must reach "Payment was successful"; rows with expect=validation must show the
 * expected client-side message and keep the Check payment button disabled.
 */
public class PaymentMatrixTests extends BaseTest {

  @DataProvider(name = "paymentMatrix", parallel = true)
  public Object[][] paymentMatrix() {
    return ExcelUtils.asDataProvider(
        ExcelUtils.readSheet("testdata/payment_matrix.xlsx", "payments"));
  }

  @Test(
      groups = {"regression", "checkout", "payments"},
      dataProvider = "paymentMatrix",
      description = "Payment matrix row from Excel")
  public void paymentMatrixRow(Map<String, String> row) {
    log.info(
        "Payment case {} ({}): {}",
        row.get("case_id"),
        row.get("method"),
        row.get("healthcare_mapping"));
    PaymentDetails details = toDetails(row);
    User user = ShopFlows.registerAndLogin();
    ShopFlows.addFirstInStockProduct(1);
    CheckoutPaymentStep payment =
        new CartPage()
            .open()
            .proceedToCheckout()
            .proceed()
            .houseNumber(user.houseNumber())
            .proceed();

    payment.fill(details);

    if ("success".equals(row.get("expect"))) {
      payment.checkPayment();
      assertThat(payment.isPaymentSuccessful())
          .as("payment accepted for %s", row.get("case_id"))
          .isTrue();
      assertThat(payment.paymentMessage()).isEqualTo(row.get("expected_message"));
      assertThat(payment.finishLabel()).isEqualTo("Confirm");
    } else {
      assertThat(payment.validationErrors())
          .as("validation for %s", row.get("case_id"))
          .contains(row.get("expected_message"));
      assertThat(payment.isFinishEnabled())
          .as("Check payment disabled for %s", row.get("case_id"))
          .isFalse();
    }
  }

  private static PaymentDetails toDetails(Map<String, String> row) {
    Map<String, String> fields = new LinkedHashMap<>();
    for (int i = 1; i <= 4; i++) {
      String field = row.getOrDefault("field_" + i, "");
      if (!field.isBlank()) {
        fields.put(field, row.getOrDefault("value_" + i, ""));
      }
    }
    return new PaymentDetails(PaymentMethod.fromValue(row.get("method")), fields);
  }
}
