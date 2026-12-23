package io.github.manojmadd.bdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.manojmadd.bdd.ScenarioContext;
import io.github.manojmadd.framework.pages.shop.HomePage;

public class CatalogueSteps {

  private HomePage home() {
    if (!ScenarioContext.has("home")) {
      ScenarioContext.put("home", new HomePage().open());
    }
    return ScenarioContext.get("home");
  }

  @Given("the shop home page is open")
  public void homePageOpen() {
    home();
  }

  @When("the customer searches for {string}")
  public void searchesFor(String query) {
    home().search(query);
  }

  @When("the customer filters by category {string}")
  public void filtersByCategory(String category) {
    HomePage home = home();
    home.refreshGrid(() -> home.filters().toggleCategory(category));
  }

  @Then("every product shown contains {string}")
  public void everyProductContains(String text) {
    assertThat(home().productNames())
        .isNotEmpty()
        .allSatisfy(n -> assertThat(n).containsIgnoringCase(text));
  }

  @Then("the result count line reports the products found for {string}")
  public void resultCountLine(String query) {
    HomePage home = home();
    assertThat(home.searchResultCount()).isPositive().isEqualTo(home.productNames().size());
  }

  @Then("fewer products are shown than on the full first page")
  public void fewerProducts() {
    assertThat(home().productNames()).isNotEmpty().hasSizeLessThan(9);
  }
}
