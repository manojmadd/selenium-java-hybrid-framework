package io.github.manojmadd.tests.auth;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.auth.AccountPage;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class RegistrationTests extends BaseTest {

  @Test(
      groups = {"smoke", "regression", "auth"},
      description = "New customer registers and can log in with the new account")
  public void newCustomerCanRegisterAndLogin() {
    User user = UserBuilder.aUser().build();

    LoginPage login = new RegisterPage().open().register(user);
    AccountPage account = login.loginAs(user.email(), user.password());

    assertThat(account.pageTitle()).isEqualTo("My account");
    assertThat(account.header().userMenuText()).isEqualTo(user.fullName());
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Submitting an empty form shows a message for every required field")
  public void emptyFormShowsAllRequiredMessages() {
    RegisterPage page = new RegisterPage().open().submit();

    for (String field :
        new String[] {
          "first-name",
          "last-name",
          "dob",
          "country",
          "postal_code",
          "house_number",
          "street",
          "city",
          "state",
          "phone",
          "email",
          "password"
        }) {
      assertThat(page.hasErrorFor(field)).as("error shown for " + field).isTrue();
    }
    assertThat(page.isStillOnRegisterPage()).isTrue();
  }

  @DataProvider(name = "invalidFields", parallel = true)
  public Object[][] invalidFields() {
    return new Object[][] {
      {"password too short", UserBuilder.aUser().password("Ab1!").build(), "password"},
      {"malformed email", UserBuilder.aUser().email("not-an-email").build(), "email"},
      {"bad date format", UserBuilder.aUser().dateOfBirth("31/12/1990").build(), "dob"},
      {"letters in phone", UserBuilder.aUser().phone("98765abcde").build(), "phone"},
    };
  }

  @Test(
      groups = {"regression", "auth"},
      dataProvider = "invalidFields",
      description = "One invalid field blocks registration and is flagged")
  public void invalidFieldBlocksRegistration(String caseName, User user, String field) {
    RegisterPage page = new RegisterPage().open().fill(user).submit();

    assertThat(page.hasErrorFor(field)).as(caseName + ": error for " + field).isTrue();
    assertThat(page.isStillOnRegisterPage()).as(caseName + ": still on register page").isTrue();
  }

  @Test(
      groups = {"regression", "auth"},
      description = "Registering the demo customer's email again is refused")
  public void duplicateEmailIsRefused() {
    User user = UserBuilder.aUser().email(config.customerEmail()).build();

    RegisterPage page = new RegisterPage().open().fill(user).submit();

    assertThat(page.registerError()).containsIgnoringCase("already");
    assertThat(page.isStillOnRegisterPage()).isTrue();
  }
}
