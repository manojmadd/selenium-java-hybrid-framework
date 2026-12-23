package io.github.manojmadd.tests.shop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

public class SearchTests extends BaseTest {

  @Test(
      groups = {"smoke", "regression", "shop"},
      description = "Home page lists a full page of products")
  public void homePageListsProducts() {
    HomePage home = new HomePage().open();

    assertThat(home.title()).contains("Practice Software Testing");
    assertThat(home.productCount()).as("products on page 1").isEqualTo(9);
    assertThat(home.productNames()).allSatisfy(name -> assertThat(name).isNotBlank());
    assertThat(home.productPrices()).allSatisfy(price -> assertThat(price).isPositive());
  }

  @Test(
      groups = {"smoke", "regression", "shop"},
      description = "Search narrows the grid to matching products")
  public void searchFiltersProducts() {
    HomePage home = new HomePage().open().search("Pliers");

    assertThat(home.searchCaption()).contains("Pliers");
    assertThat(home.searchResultCount()).isEqualTo(home.productCount());
    assertThat(home.productNames()).isNotEmpty().allMatch(name -> name.contains("Pliers"));
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Search is case-insensitive")
  public void searchIsCaseInsensitive() {
    HomePage home = new HomePage().open().search("hammer");

    assertThat(home.productNames())
        .isNotEmpty()
        .allMatch(name -> name.toLowerCase().contains("hammer"));
  }

  @Test(
      groups = {"regression", "shop"},
      description = "No match shows the empty-state message")
  public void unknownTermShowsNoResults() {
    HomePage home = new HomePage().open().search("zzzz-no-such-tool");

    assertThat(home.hasNoResults()).isTrue();
    assertThat(home.productCount()).isZero();
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Reset returns the full first page")
  public void resetRestoresFullGrid() {
    HomePage home = new HomePage().open().search("Pliers").resetSearch();

    assertThat(home.productCount()).isEqualTo(9);
  }
}
