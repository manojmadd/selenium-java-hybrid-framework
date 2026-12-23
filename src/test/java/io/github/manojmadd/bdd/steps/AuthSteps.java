package io.github.manojmadd.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.manojmadd.bdd.ScenarioContext;
import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.auth.AccountPage;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;

public class AuthSteps {

  @Given("a registered customer")
  public void aRegisteredCustomer() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user);
    ScenarioContext.put("user", user);
  }

  @Given("the customer is signed in")
  public void theCustomerIsSignedIn() {
    if (!ScenarioContext.has("user")) {
      aRegisteredCustomer();
    }
    User user = ScenarioContext.get("user");
    AccountPage account = new LoginPage().open().loginAs(user.email(), user.password());
    ScenarioContext.put("account", account);
  }

  @When("the customer signs in with the right password")
  public void signsInWithRightPassword() {
    User user = ScenarioContext.get("user");
    ScenarioContext.put("account", new LoginPage().open().loginAs(user.email(), user.password()));
  }

  @When("the customer signs in with password {string}")
  public void signsInWithPassword(String password) {
    User user = ScenarioContext.get("user");
    ScenarioContext.put(
        "login", new LoginPage().open().loginExpectingError(user.email(), password));
  }

  @Then("the account page greets the customer by name")
  public void accountPageGreets() {
    User user = ScenarioContext.get("user");
    AccountPage account = ScenarioContext.get("account");
    assertThat(account.pageTitle()).isEqualTo("My account");
    assertThat(account.header().userMenuText()).isEqualTo(user.fullName());
  }

  @Then("the login error {string} is shown")
  public void loginErrorShown(String message) {
    LoginPage login = ScenarioContext.get("login");
    assertThat(login.loginError()).isEqualTo(message);
  }
}
