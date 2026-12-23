package io.github.manojmadd.tests.base;

import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;
import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.framework.pages.shop.ProductDetailPage;
import java.util.List;

/**
 * Reusable journeys so each test asserts one thing and the setup reads as prose. Lives in the test
 * tree because it knows about the shop's business flow, not about Selenium.
 */
public final class ShopFlows {

  private ShopFlows() {}

  /** Register a fresh customer and sign in; returns the user for later assertions. */
  public static User registerAndLogin() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user);
    new LoginPage().open().loginAs(user.email(), user.password());
    return user;
  }

  /** Opens the first in-stock product on the home page and adds {@code quantity} to the cart. */
  public static ProductDetailPage addFirstInStockProduct(int quantity) {
    HomePage home = new HomePage().open();
    List<String> outOfStock = home.outOfStockProductNames();
    String name =
        home.productNames().stream().filter(n -> !outOfStock.contains(n)).findFirst().orElseThrow();
    ProductDetailPage product = home.openProduct(name);
    if (quantity != 1) {
      product.setQuantity(quantity);
    }
    product.addToCart();
    product.toast().waitUntilGone();
    return product;
  }

  /** Adds {@code count} distinct in-stock products (one each) and returns their names. */
  public static List<String> addDistinctProducts(int count) {
    HomePage home = new HomePage().open();
    List<String> outOfStock = home.outOfStockProductNames();
    List<String> names =
        home.productNames().stream().filter(n -> !outOfStock.contains(n)).limit(count).toList();
    for (String name : names) {
      ProductDetailPage product = new HomePage().open().openProduct(name);
      product.addToCart();
      product.toast().waitUntilGone();
    }
    return names;
  }
}
