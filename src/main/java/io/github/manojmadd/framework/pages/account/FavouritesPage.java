package io.github.manojmadd.framework.pages.account;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

/** /account/favorites: one card per favourite with a delete button. */
public class FavouritesPage extends BasePage {

  private static final By TITLE = dataTest("page-title");
  private static final By CARD = dataTestStartsWith("favorite-");
  private static final By NAME = dataTest("product-name");
  private static final By DELETE = dataTest("delete");
  private static final By EMPTY =
      By.xpath(
          "//*[contains(normalize-space(),'no favorites') or contains(normalize-space(),'No favorites')]");

  public FavouritesPage open() {
    open("/account/favorites");
    WaitUtils.textPresent(driver, TITLE, "Favorites");
    waitForList();
    return this;
  }

  /**
   * Angular shows the empty-state copy while the request is still in flight, so "empty" can only be
   * concluded after the cards had a fair chance to arrive.
   */
  private void waitForList() {
    try {
      WaitUtils.until(
          driver, Duration.ofSeconds(5), d -> !d.findElements(CARD).isEmpty(), "favourite cards");
    } catch (TimeoutException e) {
      find(EMPTY);
    }
  }

  public List<String> productNames() {
    return texts(NAME);
  }

  public int count() {
    return findAll(CARD).size();
  }

  public boolean isEmptyMessageShown() {
    return isDisplayed(EMPTY);
  }

  public FavouritesPage remove(String productName) {
    By delete =
        By.xpath(
            "//div[starts-with(@data-test,'favorite-')][.//h5[normalize-space()='"
                + productName
                + "']]//button[@data-test='delete']");
    int before = count();
    click(delete);
    WaitUtils.until(
        driver, d -> d.findElements(CARD).size() == before - 1, "Expected favourite removed");
    return this;
  }

  /** Test hygiene: start from an empty list. */
  public FavouritesPage removeAll() {
    while (count() > 0) {
      int before = count();
      click(DELETE);
      WaitUtils.until(
          driver, d -> d.findElements(CARD).size() < before, "Expected a favourite to be removed");
    }
    return this;
  }
}
