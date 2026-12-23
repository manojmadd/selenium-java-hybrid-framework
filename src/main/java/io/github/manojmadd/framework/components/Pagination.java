package io.github.manojmadd.framework.components;

import io.github.manojmadd.framework.pages.base.BasePage;
import java.util.List;
import org.openqa.selenium.By;

/** Bootstrap pagination under the product grid and on account tables. */
public class Pagination extends BasePage {

  private static final By PREV = dataTest("pagination-prev");
  private static final By NEXT = dataTest("pagination-next");
  private static final By ACTIVE = By.cssSelector(".pagination .page-item.active");
  private static final By PAGE_LINKS = By.cssSelector(".pagination .page-item .page-link");

  public boolean isVisible() {
    return isDisplayed(PAGE_LINKS);
  }

  public int activePage() {
    return Integer.parseInt(text(ACTIVE));
  }

  public List<String> pageLabels() {
    return texts(PAGE_LINKS);
  }

  public int lastPageNumber() {
    return pageLabels().stream()
        .filter(l -> l.matches("\\d+"))
        .mapToInt(Integer::parseInt)
        .max()
        .orElse(1);
  }

  public Pagination next() {
    scrollIntoView(NEXT);
    click(NEXT);
    return this;
  }

  public Pagination previous() {
    scrollIntoView(PREV);
    click(PREV);
    return this;
  }

  public Pagination goTo(int page) {
    By link =
        By.xpath(
            "//ul[contains(@class,'pagination')]//*[contains(@class,'page-link')][normalize-space()='"
                + page
                + "']");
    scrollIntoView(link);
    click(link);
    return this;
  }

  public boolean isPreviousDisabled() {
    return attribute(By.cssSelector(".pagination .page-item:first-child"), "class")
        .contains("disabled");
  }

  public boolean isNextDisabled() {
    return attribute(By.cssSelector(".pagination .page-item:last-child"), "class")
        .contains("disabled");
  }
}
