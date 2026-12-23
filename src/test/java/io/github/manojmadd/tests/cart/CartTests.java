package io.github.manojmadd.tests.cart;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.checkout.CartPage;
import io.github.manojmadd.framework.pages.shop.ProductDetailPage;
import io.github.manojmadd.framework.utils.PriceUtils;
import io.github.manojmadd.tests.base.BaseTest;
import io.github.manojmadd.tests.base.ShopFlows;
import java.math.BigDecimal;
import java.util.List;
import org.testng.annotations.Test;

/** The cart is the "order basket" of the healthcare mapping: line maths must always reconcile. */
public class CartTests extends BaseTest {

  @Test(
      groups = {"smoke", "regression", "cart"},
      description = "Adding a product shows it in the cart with the right unit price and badge")
  public void addedProductAppearsInCart() {
    ProductDetailPage product = ShopFlows.addFirstInStockProduct(1);
    String name = product.name();
    BigDecimal unitPrice = BigDecimal.valueOf(product.unitPrice()).setScale(2);

    assertThat(product.header().cartQuantity()).isEqualTo(1);
    CartPage cart = new CartPage().open();
    assertThat(cart.productTitles()).containsExactly(name);
    assertThat(cart.unitPrice(name)).isEqualByComparingTo(unitPrice);
    assertThat(cart.total()).isEqualByComparingTo(unitPrice);
  }

  @Test(
      groups = {"regression", "cart"},
      description = "Line price is unit price x quantity after the quantity is changed in the cart")
  public void changingQuantityRepricesLine() {
    String name = ShopFlows.addFirstInStockProduct(1).name();
    CartPage cart = new CartPage().open();
    BigDecimal unit = cart.unitPrice(name);

    cart.setQuantity(name, 3);

    assertThat(cart.linePrice(name)).isEqualByComparingTo(PriceUtils.lineTotal(unit, 3));
    assertThat(cart.total()).isEqualByComparingTo(PriceUtils.lineTotal(unit, 3));
  }

  @Test(
      groups = {"regression", "cart"},
      description = "Cart total equals the sum of all line prices for several products")
  public void totalIsSumOfLines() {
    List<String> names = ShopFlows.addDistinctProducts(3);
    CartPage cart = new CartPage().open();

    assertThat(cart.productTitles()).containsExactlyInAnyOrderElementsOf(names);
    assertThat(cart.total()).isEqualByComparingTo(PriceUtils.sum(cart.linePrices()));
  }

  @Test(
      groups = {"regression", "cart"},
      description = "Removing a line drops it from the cart and the total")
  public void removingLineUpdatesTotal() {
    List<String> names = ShopFlows.addDistinctProducts(2);
    CartPage cart = new CartPage().open();
    BigDecimal keptLine = cart.linePrice(names.get(1));

    cart.remove(names.get(0));

    assertThat(cart.productTitles()).containsExactly(names.get(1));
    assertThat(cart.total()).isEqualByComparingTo(keptLine);
  }

  @Test(
      groups = {"regression", "cart"},
      description = "Quantity chosen on the product page carries into the cart")
  public void productPageQuantityCarriesToCart() {
    ProductDetailPage product = ShopFlows.addFirstInStockProduct(2);
    String name = product.name();

    CartPage cart = new CartPage().open();

    assertThat(cart.quantity(name)).isEqualTo(2);
    assertThat(cart.linePrice(name))
        .isEqualByComparingTo(PriceUtils.lineTotal(cart.unitPrice(name), 2));
  }
}
