package io.github.manojmadd.framework.pages.admin;

import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.TableUtils;
import io.github.manojmadd.framework.utils.WaitUtils;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;

/**
 * Shared shape of the admin list screens (orders, products, users): a page title, an optional
 * search form named {@code <entity>-search-*}, a table and pagination. Read-only on purpose: the
 * admin account is shared with everyone on the internet, so the suite never edits or deletes.
 */
public abstract class AdminPage extends BasePage {

  private static final By TITLE = dataTest("page-title");
  private static final By TABLE = By.cssSelector("table");
  private static final By ROW = By.cssSelector("table tbody tr");
  private static final By ADMIN_NAV = dataTest("nav-admin-dashboard");

  protected abstract String path();

  protected abstract String entity();

  protected abstract String expectedTitle();

  @SuppressWarnings("unchecked")
  public <T extends AdminPage> T open() {
    open(path());
    WaitUtils.textPresent(driver, TITLE, expectedTitle());
    waitForRows();
    return (T) this;
  }

  public boolean isAdminNavShown() {
    return isDisplayed(ADMIN_NAV);
  }

  public String pageTitle() {
    return text(TITLE);
  }

  public int rowCount() {
    return findAll(ROW).size();
  }

  public List<Map<String, String>> rows() {
    return TableUtils.rows(find(TABLE));
  }

  public List<String> column(String header) {
    return TableUtils.column(find(TABLE), header);
  }

  public List<String> headers() {
    return TableUtils.headers(find(TABLE));
  }

  /** Types a query, submits and waits for the table to change. */
  public <T extends AdminPage> T search(String query) {
    List<String> before = firstColumn();
    type(dataTest(entity() + "-search-query"), query);
    click(dataTest(entity() + "-search-submit"));
    WaitUtils.until(
        driver,
        d -> !firstColumn().equals(before),
        "Expected the " + entity() + " table to change for '" + query + "'");
    return self();
  }

  public <T extends AdminPage> T resetSearch() {
    List<String> before = firstColumn();
    click(dataTest(entity() + "-search-reset"));
    WaitUtils.until(
        driver, d -> !firstColumn().equals(before), "Expected the " + entity() + " table to reset");
    return self();
  }

  @SuppressWarnings("unchecked")
  private <T extends AdminPage> T self() {
    return (T) this;
  }

  private List<String> firstColumn() {
    return texts(By.cssSelector("table tbody tr td:first-child"));
  }

  private void waitForRows() {
    try {
      WaitUtils.until(
          driver,
          java.time.Duration.ofSeconds(8),
          d -> !d.findElements(ROW).isEmpty(),
          "admin rows");
    } catch (org.openqa.selenium.TimeoutException ignored) {
      // an empty result is a legitimate state for a search
    }
  }
}
