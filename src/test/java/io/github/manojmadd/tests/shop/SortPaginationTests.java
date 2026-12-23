package io.github.manojmadd.tests.shop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.components.FilterPanel.Sort;
import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.tests.base.BaseTest;
import java.util.Comparator;
import java.util.List;
import org.testng.annotations.Test;

public class SortPaginationTests extends BaseTest {

  @Test(
      groups = {"regression", "shop"},
      description = "Sort by name A-Z orders the page alphabetically")
  public void sortByNameAscending() {
    HomePage home = new HomePage().open();
    home.refreshGrid(() -> home.filters().sortBy(Sort.NAME_ASC));

    List<String> names = home.productNames();
    assertThat(names).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Sort by price low-high orders the page by price")
  public void sortByPriceAscending() {
    HomePage home = new HomePage().open();
    home.refreshGrid(() -> home.filters().sortBy(Sort.PRICE_ASC));

    assertThat(home.productPrices()).isSortedAccordingTo(Comparator.naturalOrder());
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Sort by price high-low orders the page descending")
  public void sortByPriceDescending() {
    HomePage home = new HomePage().open();
    home.refreshGrid(() -> home.filters().sortBy(Sort.PRICE_DESC));

    assertThat(home.productPrices()).isSortedAccordingTo(Comparator.reverseOrder());
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Next page shows different products and updates the active page")
  public void nextPageShowsDifferentProducts() {
    HomePage home = new HomePage().open();
    List<String> firstPage = home.productNames();
    assertThat(home.pagination().activePage()).isEqualTo(1);
    assertThat(home.pagination().isPreviousDisabled()).isTrue();

    home.refreshGrid(() -> home.pagination().next());

    assertThat(home.pagination().activePage()).isEqualTo(2);
    assertThat(home.productNames()).isNotEmpty().doesNotContainAnyElementsOf(firstPage);
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Last page disables Next")
  public void lastPageDisablesNext() {
    HomePage home = new HomePage().open();
    int last = home.pagination().lastPageNumber();
    home.refreshGrid(() -> home.pagination().goTo(last));

    assertThat(home.pagination().activePage()).isEqualTo(last);
    assertThat(home.pagination().isNextDisabled()).isTrue();
    assertThat(home.productCount()).isBetween(1, 9);
  }
}
