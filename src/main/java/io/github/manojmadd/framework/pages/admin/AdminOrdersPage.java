package io.github.manojmadd.framework.pages.admin;

import java.util.List;

/** /admin/orders: Invoice Number | Billing Address | Invoice Date | Status | Total, searchable. */
public class AdminOrdersPage extends AdminPage {

  @Override
  protected String path() {
    return "/admin/orders";
  }

  @Override
  protected String entity() {
    return "order";
  }

  @Override
  protected String expectedTitle() {
    return "Order";
  }

  public List<String> invoiceNumbers() {
    return column("Invoice Number");
  }

  public List<String> statuses() {
    return column("Status");
  }
}
