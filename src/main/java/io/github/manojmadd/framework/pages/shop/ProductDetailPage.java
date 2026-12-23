package io.github.manojmadd.framework.pages.shop;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/** Single product page: name, price, quantity and add-to-cart. */
public class ProductDetailPage extends BasePage {

  private static final By NAME = dataTest("product-name");
  private static final By PRICE = dataTest("unit-price");
  private static final By QUANTITY = dataTest("quantity");
  private static final By INCREASE = dataTest("increase-quantity");
  private static final By DECREASE = dataTest("decrease-quantity");
  private static final By ADD_TO_CART = dataTest("add-to-cart");
  private static final By ADD_TO_FAVOURITES = dataTest("add-to-favorites");
  private static final By TOAST = By.cssSelector("[role='alert'], .toast-message");

  public ProductDetailPage waitForLoaded() {
    WaitUtils.urlContains(driver, "/product/");
    find(NAME);
    return this;
  }

  public String name() {
    return text(NAME);
  }

  public double unitPrice() {
    return Double.parseDouble(text(PRICE).replace("$", "").trim());
  }

  public int quantity() {
    return Integer.parseInt(find(QUANTITY).getDomProperty("value"));
  }

  public ProductDetailPage setQuantity(int quantity) {
    type(QUANTITY, String.valueOf(quantity));
    return this;
  }

  public ProductDetailPage increaseQuantity() {
    click(INCREASE);
    return this;
  }

  public ProductDetailPage decreaseQuantity() {
    click(DECREASE);
    return this;
  }

  public ProductDetailPage addToCart() {
    click(ADD_TO_CART);
    WaitUtils.visible(driver, TOAST);
    return this;
  }

  public ProductDetailPage addToFavourites() {
    click(ADD_TO_FAVOURITES);
    return this;
  }

  public String toastText() {
    return text(TOAST);
  }
}
