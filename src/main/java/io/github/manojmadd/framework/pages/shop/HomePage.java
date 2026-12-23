package io.github.manojmadd.framework.pages.shop;

import io.github.manojmadd.framework.components.Header;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

/** Toolshop landing page: search, filters and the product grid. */
public class HomePage extends BasePage {

  // the anchor only: product-name / product-price inside the card share the prefix
  private static final By PRODUCT_CARD = By.cssSelector("a.card[data-test^='product-']");
  private static final By PRODUCT_NAME = dataTest("product-name");
  private static final By PRODUCT_PRICE = dataTest("product-price");
  private static final By SEARCH_INPUT = dataTest("search-query");
  private static final By SEARCH_SUBMIT = dataTest("search-submit");
  private static final By SEARCH_RESET = dataTest("search-reset");
  private static final By SEARCH_CAPTION = dataTest("search-caption");
  private static final By SEARCH_RESULT_COUNT = dataTest("search-result-count");
  private static final By SORT = dataTest("sort");
  private static final By NO_RESULTS = dataTest("no-results");
  private static final By SKELETON = By.cssSelector(".skeleton");

  private final Header header = new Header();

  public HomePage open() {
    open("/");
    waitForProducts();
    return this;
  }

  public Header header() {
    return header;
  }

  /** The grid renders skeleton cards first, then real products; wait for the swap. */
  public HomePage waitForProducts() {
    WaitUtils.invisible(driver, SKELETON);
    WaitUtils.atLeast(driver, PRODUCT_CARD, 1);
    return this;
  }

  public List<WebElement> productCards() {
    return findAll(PRODUCT_CARD);
  }

  public int productCount() {
    return productCards().size();
  }

  public List<String> productNames() {
    return texts(PRODUCT_NAME);
  }

  public List<Double> productPrices() {
    return texts(PRODUCT_PRICE).stream()
        .map(t -> Double.parseDouble(t.replace("$", "").trim()))
        .toList();
  }

  public HomePage search(String query) {
    type(SEARCH_INPUT, query);
    click(SEARCH_SUBMIT);
    // The caption and the count line render before the grid is swapped, and the count line
    // briefly shows the previous total. Done = count line names this query AND the number of
    // cards equals the announced count (0 cards for a no-results search).
    WaitUtils.until(
        driver,
        d -> {
          try {
            List<WebElement> counts = d.findElements(SEARCH_RESULT_COUNT);
            if (counts.isEmpty()) {
              return false;
            }
            String line = counts.get(0).getText();
            if (!line.contains("'" + query + "'")) {
              return false;
            }
            int announced = Integer.parseInt(line.trim().split(" ")[0]);
            return d.findElements(PRODUCT_CARD).size() == announced;
          } catch (StaleElementReferenceException | NumberFormatException e) {
            return false;
          }
        },
        "Expected the result count line and the product grid for '" + query + "'");
    return this;
  }

  public HomePage resetSearch() {
    click(SEARCH_RESET);
    waitForProducts();
    return this;
  }

  public boolean hasNoResults() {
    return isDisplayed(NO_RESULTS);
  }

  public String searchCaption() {
    return text(SEARCH_CAPTION);
  }

  /** "4 products found for 'Pliers'" -> 4. */
  public int searchResultCount() {
    return Integer.parseInt(text(SEARCH_RESULT_COUNT).split(" ")[0]);
  }

  public ProductDetailPage openProduct(String name) {
    By card =
        By.xpath(
            "//a[starts-with(@data-test,'product-')][.//h5[normalize-space()='" + name + "']]");
    click(card);
    return new ProductDetailPage();
  }

  public ProductDetailPage openFirstProduct() {
    String name = productNames().get(0);
    return openProduct(name);
  }

  public HomePage sortBy(String visibleText) {
    new org.openqa.selenium.support.ui.Select(find(SORT)).selectByVisibleText(visibleText);
    WaitUtils.invisible(driver, SKELETON);
    waitForProducts();
    return this;
  }
}
