package io.github.manojmadd.tests.shop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

public class FilterTests extends BaseTest {

  @Test(
      groups = {"regression", "shop"},
      description = "Category filter keeps only products of that category")
  public void categoryFilterNarrowsGrid() {
    HomePage home = new HomePage().open();
    home.refreshGrid(() -> home.filters().toggleCategory("Hammer"));

    assertThat(home.filters().isCategoryChecked("Hammer")).isTrue();
    assertThat(home.productNames()).isNotEmpty().allMatch(n -> n.toLowerCase().contains("hammer"));
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Unchecking the category restores the full grid")
  public void clearingCategoryRestoresGrid() {
    HomePage home = new HomePage().open();
    home.refreshGrid(() -> home.filters().toggleCategory("Pliers"));
    home.refreshGrid(() -> home.filters().toggleCategory("Pliers"));

    assertThat(home.productCount()).isEqualTo(9);
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Brand filter changes the grid and keeps results")
  public void brandFilterChangesGrid() {
    HomePage home = new HomePage().open();
    var before = home.productNames();
    home.refreshGrid(() -> home.filters().toggleBrand("ForgeFlex Tools"));

    assertThat(home.productNames()).isNotEmpty().isNotEqualTo(before);
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Category navigation page shows its title and filter tree")
  public void categoryPageShowsTitle() {
    HomePage page = new HomePage().openCategory("hand-tools");

    assertThat(page.pageTitle()).isEqualTo("Category: Hand Tools");
    assertThat(page.filters().categoryLabels()).contains("Hammer", "Pliers", "Wrench");
    assertThat(page.productCount()).isPositive();
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Lowering the max price hides products above it")
  public void priceSliderFiltersByMaxPrice() {
    HomePage home = new HomePage().open();
    home.refreshGrid(() -> home.filters().dragMaxPriceLeft(0.3));
    double max = Double.parseDouble(home.filters().sliderMaxValue());

    assertThat(max).isLessThan(100);
    assertThat(home.productPrices()).allSatisfy(p -> assertThat(p).isLessThanOrEqualTo(max));
  }
}
