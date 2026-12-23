package io.github.manojmadd.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.manojmadd.bdd.ScenarioContext;
import io.github.manojmadd.framework.pages.support.ContactPage;
import io.github.manojmadd.framework.utils.RandomUtils;

public class SupportSteps {

  @When("a guest sends a {string} message of at least 50 characters")
  public void guestSendsMessage(String subject) {
    ContactPage contact =
        new ContactPage()
            .open()
            .fill(
                "Asha",
                "Patient",
                RandomUtils.email("asha"),
                subject,
                "My order arrived with a damaged box and I would like to know how to return it, thank you.")
            .submit();
    ScenarioContext.put("contact", contact);
  }

  @Then("the shop thanks the guest for the message")
  public void shopThanks() {
    ContactPage contact = ScenarioContext.get("contact");
    assertThat(contact.successMessage()).contains("Thanks for your message");
  }
}
