package io.github.manojmadd.framework.pages.shop;

import io.github.manojmadd.framework.components.Header;
import io.github.manojmadd.framework.components.Toast;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/** Single product page: name, price, quantity, add-to-cart, favourites, specifications. */
public class ProductDetailPage extends BasePage {

  private static final By NAME = dataTest("product-name");
  private static final By PRICE = dataTest("unit-price");
  private static final By DESCRIPTION = dataTest("product-description");
  private static final By QUANTITY = dataTest("quantity");
  private static final By INCREASE = dataTest("increase-quantity");
  private static final By DECREASE = dataTest("decrease-quantity");
  private static final By ADD_TO_CART = dataTest("add-to-cart");
  private static final By ADD_TO_FAVOURITES = dataTest("add-to-favorites");
  private static final By OUT_OF_STOCK = dataTest("out-of-stock");
  private static final By SPEC_ROWS = dataTest("spec-row");

  private final Toast toast = new Toast();
  private final Header header = new Header();

  public ProductDetailPage waitForLoaded() {
    WaitUtils.urlContains(driver, "/product/");
    find(NAME);
    find(PRICE);
    return this;
  }

  public Header header() {
    return header;
  }

  public String name() {
    return text(NAME);
  }

  public double unitPrice() {
    return Double.parseDouble(text(PRICE).replace("$", "").trim());
  }

  public String description() {
    return text(DESCRIPTION);
  }

  public int quantity() {
    return Integer.parseInt(find(QUANTITY).getDomProperty("value"));
  }

  public ProductDetailPage setQuantity(int quantity) {
    replaceValue(QUANTITY, String.valueOf(quantity));
    WaitUtils.until(driver, d -> quantity() == quantity, "Expected quantity " + quantity);
    return this;
  }

  public ProductDetailPage increaseQuantity() {
    int before = quantity();
    click(INCREASE);
    WaitUtils.until(driver, d -> quantity() == before + 1, "Expected quantity " + (before + 1));
    return this;
  }

  public ProductDetailPage decreaseQuantity() {
    int before = quantity();
    click(DECREASE);
    WaitUtils.until(driver, d -> quantity() == before - 1, "Expected quantity " + (before - 1));
    return this;
  }

  public boolean isOutOfStock() {
    return isDisplayed(OUT_OF_STOCK);
  }

  public boolean isAddToCartEnabled() {
    return find(ADD_TO_CART).isEnabled();
  }

  public boolean isQuantityEnabled() {
    return find(QUANTITY).isEnabled();
  }

  public ProductDetailPage addToCart() {
    click(ADD_TO_CART);
    find(By.cssSelector("#toast-container .toast-message, .toast-message"));
    return this;
  }

  public ProductDetailPage addToFavourites() {
    click(ADD_TO_FAVOURITES);
    find(By.cssSelector("#toast-container .toast-message, .toast-message"));
    return this;
  }

  public Toast toast() {
    return toast;
  }

  public String toastText() {
    return toast.message();
  }

  public int specificationCount() {
    return findAll(SPEC_ROWS).size();
  }
}
