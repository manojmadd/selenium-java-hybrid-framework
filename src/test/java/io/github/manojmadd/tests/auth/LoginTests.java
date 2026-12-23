package io.github.manojmadd.tests.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.auth.AccountPage;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

/**
 * Every login test uses a user it registered itself. Toolshop locks an account after three wrong
 * passwords (HTTP 423, permanent until the data reset), and the shared demo customer is used by
 * everyone on the internet, so a test that depends on it is flaky by design.
 */
public class LoginTests extends BaseTest {

  private User freshUser() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user);
    return user;
  }

  @Test(
      groups = {"smoke", "regression", "auth"},
      description = "Registered customer signs in and lands on the account page")
  public void customerCanLogin() {
    User user = freshUser();

    AccountPage account = new LoginPage().open().loginAs(user.email(), user.password());

    assertThat(account.isLoaded()).as("account page loaded").isTrue();
    assertThat(account.pageTitle()).isEqualTo("My account");
    assertThat(account.header().userMenuText()).isEqualTo(user.fullName());
  }

  @Test(
      groups = {"smoke", "regression", "auth"},
      description = "Wrong password shows the login error and stays on the page")
  public void wrongPasswordIsRejected() {
    User user = freshUser();

    LoginPage login = new LoginPage().open().loginExpectingError(user.email(), "definitely-wrong");

    assertThat(login.loginError()).isEqualTo("Invalid email or password");
    assertThat(login.currentUrl()).contains("/auth/login");
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Unknown email is rejected with the same generic message")
  public void unknownEmailIsRejected() {
    LoginPage login =
        new LoginPage()
            .open()
            .loginExpectingError("nobody." + System.nanoTime() + "@example.test", "Welcome01!");

    assertThat(login.loginError()).isEqualTo("Invalid email or password");
  }

  @Test(
      groups = {"regression", "auth"},
      description =
          "Three wrong passwords lock the account, even for the right password afterwards")
  public void accountLocksAfterThreeFailedAttempts() {
    User user = freshUser();
    LoginPage login = new LoginPage().open();
    for (int attempt = 1; attempt <= 3; attempt++) {
      login.loginExpectingError(user.email(), "wrong-" + attempt);
    }

    login.loginExpectingError(user.email(), user.password());

    assertThat(login.loginError()).contains("Account locked");
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Empty form shows required-field messages and does not submit")
  public void emptyFieldsShowValidation() {
    LoginPage login = new LoginPage().open().submit();

    assertThat(login.emailError()).containsIgnoringCase("required");
    assertThat(login.passwordError()).containsIgnoringCase("required");
    assertThat(login.currentUrl()).contains("/auth/login");
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Malformed email shows a format message")
  public void malformedEmailShowsFormatError() {
    LoginPage login =
        new LoginPage().open().enterEmail("not-an-email").enterPassword("Welcome01!").submit();

    assertThat(login.emailError()).containsIgnoringCase("format");
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Signed-in user can sign out and sees Sign in again")
  public void userCanSignOut() {
    User user = freshUser();
    AccountPage account = new LoginPage().open().loginAs(user.email(), user.password());

    account.header().signOut();

    assertThat(new LoginPage().header().isSignInVisible()).isTrue();
  }
}
