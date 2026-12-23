package io.github.manojmadd.framework.pages.shop;

import io.github.manojmadd.framework.components.FilterPanel;
import io.github.manojmadd.framework.components.Header;
import io.github.manojmadd.framework.components.Pagination;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

/**
 * Toolshop product listing: the home page and every /category/... page share this layout (search,
 * filters, grid, pagination).
 */
public class HomePage extends BasePage {

  // the anchor only: product-name / product-price inside the card share the prefix
  private static final By PRODUCT_CARD = By.cssSelector("a.card[data-test^='product-']");
  private static final By PRODUCT_NAME = dataTest("product-name");
  private static final By PRODUCT_PRICE = dataTest("product-price");
  private static final By OUT_OF_STOCK_BADGE = dataTest("out-of-stock");
  private static final By SEARCH_INPUT = dataTest("search-query");
  private static final By SEARCH_SUBMIT = dataTest("search-submit");
  private static final By SEARCH_RESET = dataTest("search-reset");
  private static final By SEARCH_CAPTION = dataTest("search-caption");
  private static final By SEARCH_RESULT_COUNT = dataTest("search-result-count");
  private static final By PAGE_TITLE = dataTest("page-title");
  private static final By NO_RESULTS = dataTest("no-results");
  private static final By SKELETON = By.cssSelector(".skeleton");

  private final Header header = new Header();
  private final FilterPanel filters = new FilterPanel();
  private final Pagination pagination = new Pagination();

  public HomePage open() {
    open("/");
    waitForProducts();
    return this;
  }

  /** /category/hand-tools, /category/power-tools, /category/other, /category/special-tools. */
  public HomePage openCategory(String slug) {
    open("/category/" + slug);
    waitForProducts();
    return this;
  }

  public Header header() {
    return header;
  }

  public FilterPanel filters() {
    return filters;
  }

  public Pagination pagination() {
    return pagination;
  }

  /** The grid renders skeleton cards first, then real products; wait for the swap. */
  public HomePage waitForProducts() {
    WaitUtils.invisible(driver, SKELETON);
    WaitUtils.atLeast(driver, PRODUCT_CARD, 1);
    return this;
  }

  /**
   * Runs a grid-changing action (filter, sort, page) and waits until the list of names differs from
   * the snapshot taken before it. Angular re-fetches and re-renders asynchronously, so "the click
   * returned" never means "the new products are on screen".
   */
  public HomePage refreshGrid(Runnable action) {
    List<String> before = productNames();
    action.run();
    WaitUtils.until(
        driver,
        d -> {
          try {
            List<String> now =
                d.findElements(PRODUCT_NAME).stream().map(e -> e.getText().trim()).toList();
            return !now.equals(before) || !d.findElements(NO_RESULTS).isEmpty();
          } catch (StaleElementReferenceException e) {
            return false;
          }
        },
        "Expected the product grid to change");
    WaitUtils.invisible(driver, SKELETON);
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

  public List<String> outOfStockProductNames() {
    return findAll(PRODUCT_CARD).stream()
        .filter(card -> !card.findElements(OUT_OF_STOCK_BADGE).isEmpty())
        .map(card -> card.findElement(PRODUCT_NAME).getText().trim())
        .toList();
  }

  public String pageTitle() {
    return text(PAGE_TITLE);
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
    refreshGrid(() -> click(SEARCH_RESET));
    WaitUtils.invisible(driver, SEARCH_CAPTION);
    return this;
  }

  public boolean hasNoResults() {
    return isDisplayed(NO_RESULTS);
  }

  public String noResultsText() {
    return text(NO_RESULTS);
  }

  public String searchCaption() {
    return text(SEARCH_CAPTION);
  }

  /** "4 products found for 'Pliers'" -> 4. */
  public int searchResultCount() {
    return Integer.parseInt(text(SEARCH_RESULT_COUNT).trim().split(" ")[0]);
  }

  public ProductDetailPage openProduct(String name) {
    By card =
        By.xpath(
            "//a[starts-with(@data-test,'product-')][.//h5[normalize-space()='" + name + "']]");
    scrollIntoView(card);
    click(card);
    return new ProductDetailPage().waitForLoaded();
  }

  public ProductDetailPage openFirstProduct() {
    return openProduct(productNames().get(0));
  }
}
