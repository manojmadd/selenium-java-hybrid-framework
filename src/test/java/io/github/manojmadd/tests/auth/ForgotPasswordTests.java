package io.github.manojmadd.tests.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.auth.ForgotPasswordPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

public class ForgotPasswordTests extends BaseTest {

  @Test(
      groups = {"regression", "auth"},
      description = "Empty email shows the required message")
  public void emptyEmailIsRejected() {
    ForgotPasswordPage page = new ForgotPasswordPage().open().requestReset("");

    assertThat(page.emailError()).containsIgnoringCase("required");
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Known email gets a confirmation message")
  public void knownEmailGetsConfirmation() {
    ForgotPasswordPage page = new ForgotPasswordPage().open().requestReset(config.customerEmail());

    assertThat(page.alertText()).isNotBlank();
  }
}
