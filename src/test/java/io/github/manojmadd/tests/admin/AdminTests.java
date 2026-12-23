package io.github.manojmadd.tests.admin;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.pages.admin.AdminDashboardPage;
import io.github.manojmadd.framework.pages.admin.AdminOrdersPage;
import io.github.manojmadd.framework.pages.admin.AdminProductsPage;
import io.github.manojmadd.framework.pages.admin.AdminUsersPage;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Back office = pharmacy operations in the healthcare mapping. Read-only: the demo admin account is
 * shared, so if someone else has locked it (three wrong passwords) the tests skip with the reason
 * instead of failing the build.
 */
public class AdminTests extends BaseTest {

  @BeforeMethod(alwaysRun = true, dependsOnMethods = "startDriver")
  public void signInAsAdmin() {
    LoginPage login = new LoginPage().open();
    login.enterEmail(config.adminEmail()).enterPassword(config.adminPassword()).submit();
    try {
      io.github.manojmadd.framework.utils.WaitUtils.urlContains(driver(), "/admin/dashboard");
    } catch (org.openqa.selenium.TimeoutException e) {
      String error = login.hasLoginError() ? login.loginError() : "no error shown";
      if (error.contains("locked")) {
        throw new SkipException("Shared admin account is locked by another user: " + error);
      }
      throw new AssertionError("Admin sign-in failed: " + error, e);
    }
  }

  @Test(
      groups = {"regression", "admin"},
      description = "Admin lands on the dashboard with recent orders")
  public void dashboardShowsRecentOrders() {
    AdminDashboardPage dashboard = new AdminDashboardPage().open();

    assertThat(dashboard.currentUrl()).contains("/admin/dashboard");
    assertThat(dashboard.headers()).contains("Invoice Number", "Status", "Total");
    assertThat(dashboard.rowCount()).isPositive();
  }

  @Test(
      groups = {"regression", "admin"},
      description = "Orders can be searched by invoice number")
  public void ordersCanBeSearchedByInvoiceNumber() {
    AdminOrdersPage orders = new AdminOrdersPage().open();
    String invoice = orders.invoiceNumbers().get(orders.invoiceNumbers().size() - 1);

    orders.search(invoice);

    assertThat(orders.invoiceNumbers()).containsExactly(invoice);
  }

  @Test(
      groups = {"regression", "admin"},
      description = "Product search narrows the list to matching names")
  public void productSearchNarrowsList() {
    AdminProductsPage products = new AdminProductsPage().open();
    int all = products.rowCount();

    products.search("Pliers");

    assertThat(products.names())
        .isNotEmpty()
        .allSatisfy(n -> assertThat(n).containsIgnoringCase("Pliers"));
    assertThat(products.rowCount()).isLessThan(all);
    products.resetSearch();
    assertThat(products.rowCount()).isEqualTo(all);
  }

  @Test(
      groups = {"regression", "admin"},
      description = "Users list shows the demo customer and supports search by name")
  public void usersListIsSearchable() {
    AdminUsersPage users = new AdminUsersPage().open();

    assertThat(users.headers()).contains("Name", "Email");
    users.search("Jane");

    assertThat(users.names())
        .isNotEmpty()
        .allSatisfy(n -> assertThat(n).containsIgnoringCase("Jane"));
  }
}
