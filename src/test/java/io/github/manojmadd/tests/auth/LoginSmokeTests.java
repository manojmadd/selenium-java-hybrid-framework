package io.github.manojmadd.tests.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.auth.AccountPage;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

/** Login smoke: the demo customer can sign in; wrong credentials are rejected. */
public class LoginSmokeTests extends BaseTest {

  @Test(
      groups = {"smoke", "auth"},
      description = "Demo customer signs in and lands on the account page")
  public void customerCanLogin() {
    AccountPage account =
        new LoginPage().open().loginAs(config.customerEmail(), config.customerPassword());

    assertThat(account.isLoaded()).as("account page loaded").isTrue();
    assertThat(account.pageTitle()).isEqualTo("My account");
    assertThat(account.header().isUserMenuVisible()).isTrue();
  }

  @Test(
      groups = {"smoke", "auth"},
      description = "Wrong password shows the login error")
  public void wrongPasswordIsRejected() {
    LoginPage login =
        new LoginPage().open().loginExpectingError(config.customerEmail(), "definitely-wrong");

    assertThat(login.loginError()).isEqualTo("Invalid email or password");
    assertThat(login.currentUrl()).contains("/auth/login");
  }
}
