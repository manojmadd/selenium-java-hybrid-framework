package io.github.manojmadd.framework.pages.admin;

import java.util.List;

/** /admin/products: Id | Name | Stock | Price, searchable by name. */
public class AdminProductsPage extends AdminPage {

  @Override
  protected String path() {
    return "/admin/products";
  }

  @Override
  protected String entity() {
    return "product";
  }

  @Override
  protected String expectedTitle() {
    return "Products";
  }

  public List<String> names() {
    return column("Name");
  }

  public List<String> stocks() {
    return column("Stock");
  }
}
