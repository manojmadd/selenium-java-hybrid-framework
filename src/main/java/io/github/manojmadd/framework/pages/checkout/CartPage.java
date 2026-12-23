package io.github.manojmadd.framework.pages.checkout;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.PriceUtils;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;

/**
 * Checkout step 1 (/checkout): the cart table. Quantity edits re-price the line via the API, so
 * every mutation waits for the total to change.
 */
public class CartPage extends BasePage {

  private static final By ROW = By.cssSelector("table tbody tr");
  private static final By TITLE = dataTest("product-title");
  private static final By QUANTITY = dataTest("product-quantity");
  private static final By UNIT_PRICE = dataTest("product-price");
  private static final By LINE_PRICE = dataTest("line-price");
  private static final By CART_TOTAL = dataTest("cart-total");
  private static final By CONTINUE_SHOPPING = dataTest("continue-shopping");
  private static final By PROCEED = dataTest("proceed-1");
  private static final By EMPTY = By.xpath("//*[contains(normalize-space(),'cart is empty')]");

  public CartPage open() {
    open("/checkout");
    WaitUtils.until(
        driver,
        d -> !d.findElements(ROW).isEmpty() || !d.findElements(EMPTY).isEmpty(),
        "Expected cart rows or the empty-cart message");
    return this;
  }

  public boolean isEmpty() {
    return isDisplayed(EMPTY);
  }

  public int rowCount() {
    return findAll(ROW).size();
  }

  public List<String> productTitles() {
    return texts(TITLE);
  }

  public BigDecimal unitPrice(String productTitle) {
    return PriceUtils.parse(text(inRow(productTitle, UNIT_PRICE)));
  }

  public BigDecimal linePrice(String productTitle) {
    return PriceUtils.parse(text(inRow(productTitle, LINE_PRICE)));
  }

  public int quantity(String productTitle) {
    return Integer.parseInt(find(inRow(productTitle, QUANTITY)).getDomProperty("value"));
  }

  public BigDecimal total() {
    return PriceUtils.parse(text(CART_TOTAL));
  }

  public List<BigDecimal> linePrices() {
    return texts(LINE_PRICE).stream().map(PriceUtils::parse).toList();
  }

  /** Sets a line quantity and waits for the shop to re-price the line. */
  public CartPage setQuantity(String productTitle, int quantity) {
    By field = inRow(productTitle, QUANTITY);
    BigDecimal unit = unitPrice(productTitle);
    BigDecimal expectedLine = PriceUtils.lineTotal(unit, quantity);
    replaceValue(field, String.valueOf(quantity));
    // the line re-prices locally at once; the total follows after the cart API round trip
    WaitUtils.until(
        driver,
        d ->
            quantity(productTitle) == quantity
                && linePrice(productTitle).compareTo(expectedLine) == 0
                && total().compareTo(PriceUtils.sum(linePrices())) == 0,
        "Expected '"
            + productTitle
            + "' at quantity "
            + quantity
            + " to be re-priced to "
            + expectedLine
            + " and the total to follow");
    return this;
  }

  /** Removes a line (the red cross) and waits for the row to go. */
  public CartPage remove(String productTitle) {
    int before = rowCount();
    click(By.xpath(rowXpath(productTitle) + "//a[contains(@class,'btn-danger')]"));
    WaitUtils.until(
        driver,
        d -> d.findElements(ROW).size() < before || !d.findElements(EMPTY).isEmpty(),
        "Expected the row for '" + productTitle + "' to be removed");
    return this;
  }

  public CheckoutLoginStep proceedToCheckout() {
    click(PROCEED);
    WaitUtils.until(
        driver,
        d ->
            !d.findElements(dataTest("proceed-2")).isEmpty()
                || !d.findElements(dataTest("login-submit")).isEmpty(),
        "Expected the sign-in step of the checkout");
    return new CheckoutLoginStep();
  }

  public void continueShopping() {
    click(CONTINUE_SHOPPING);
    WaitUtils.urlContains(driver, "/");
  }

  private static String rowXpath(String productTitle) {
    // the title cell ends with a non-breaking space, which XPath's normalize-space() does not strip
    return "//table//tr[.//*[@data-test='product-title'][normalize-space(translate(.,'\u00a0',' '))='"
        + productTitle
        + "']]";
  }

  private static By inRow(String productTitle, By dataTestLocator) {
    String attr = dataTestLocator.toString().replaceAll(".*\\[data-test='([^']+)'\\].*", "$1");
    return By.xpath(rowXpath(productTitle) + "//*[@data-test='" + attr + "']");
  }
}
