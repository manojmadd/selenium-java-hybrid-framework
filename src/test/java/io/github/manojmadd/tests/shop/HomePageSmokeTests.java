package io.github.manojmadd.tests.shop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

/** First smoke pack: the shop is up, products render, search works. */
public class HomePageSmokeTests extends BaseTest {

  @Test(
      groups = {"smoke", "shop"},
      description = "Home page lists a full page of products")
  public void homePageListsProducts() {
    HomePage home = new HomePage().open();

    assertThat(home.title()).contains("Practice Software Testing");
    assertThat(home.productCount()).as("products on page 1").isEqualTo(9);
    assertThat(home.productNames()).allSatisfy(name -> assertThat(name).isNotBlank());
    assertThat(home.productPrices()).allSatisfy(price -> assertThat(price).isPositive());
  }

  @Test(
      groups = {"smoke", "shop"},
      description = "Search narrows the grid to matching products")
  public void searchFiltersProducts() {
    HomePage home = new HomePage().open().search("Pliers");

    assertThat(home.searchCaption()).contains("Pliers");
    assertThat(home.productNames()).isNotEmpty().allMatch(name -> name.contains("Pliers"));
  }
}
