package io.github.manojmadd.tests.shop;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.framework.pages.shop.ProductDetailPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

public class ProductDetailTests extends BaseTest {

  @Test(
      groups = {"smoke", "regression", "shop"},
      description = "Detail page shows the same name and price as the card")
  public void detailMatchesCard() {
    HomePage home = new HomePage().open();
    String name = home.productNames().get(0);
    double price = home.productPrices().get(0);

    ProductDetailPage detail = home.openProduct(name);

    assertThat(detail.name()).isEqualTo(name);
    assertThat(detail.unitPrice()).isEqualTo(price);
    assertThat(detail.description()).isNotBlank();
    assertThat(detail.specificationCount()).isPositive();
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Quantity stepper increases and decreases")
  public void quantityStepperWorks() {
    ProductDetailPage detail = openFirstInStockProduct();

    assertThat(detail.quantity()).isEqualTo(1);
    detail.increaseQuantity().increaseQuantity();
    assertThat(detail.quantity()).isEqualTo(3);
    detail.decreaseQuantity();
    assertThat(detail.quantity()).isEqualTo(2);
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Add to cart shows a toast and the cart badge")
  public void addToCartShowsToastAndBadge() {
    ProductDetailPage detail = openFirstInStockProduct().addToCart();

    assertThat(detail.toastText()).contains("Product added to shopping cart");
    assertThat(detail.header().cartQuantity()).isEqualTo(1);
  }

  @Test(
      groups = {"regression", "shop"},
      description = "Out-of-stock product cannot be added to the cart")
  public void outOfStockProductCannotBeAdded() {
    HomePage home = new HomePage().open().search("Long Nose Pliers");
    assertThat(home.outOfStockProductNames()).contains("Long Nose Pliers");

    ProductDetailPage detail = home.openProduct("Long Nose Pliers");

    assertThat(detail.isOutOfStock()).isTrue();
    assertThat(detail.isAddToCartEnabled()).isFalse();
    assertThat(detail.isQuantityEnabled()).isFalse();
  }

  /** Our own checkout tests drain stock, so the first card can be out of stock by the afternoon. */
  private static ProductDetailPage openFirstInStockProduct() {
    HomePage home = new HomePage().open();
    java.util.List<String> outOfStock = home.outOfStockProductNames();
    String name =
        home.productNames().stream().filter(n -> !outOfStock.contains(n)).findFirst().orElseThrow();
    return home.openProduct(name);
  }
}
