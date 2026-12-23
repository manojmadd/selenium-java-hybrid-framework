package io.github.manojmadd.framework.pages.admin;

/** /admin/dashboard: "Sales over the years" with the latest orders table. */
public class AdminDashboardPage extends AdminPage {

  @Override
  protected String path() {
    return "/admin/dashboard";
  }

  @Override
  protected String entity() {
    return "order";
  }

  @Override
  protected String expectedTitle() {
    return "Sales over the years";
  }
}
