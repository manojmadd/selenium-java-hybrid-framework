package io.github.manojmadd.framework.pages.admin;

import java.util.List;

/** /admin/users: Id | Name | Email, searchable. */
public class AdminUsersPage extends AdminPage {

  @Override
  protected String path() {
    return "/admin/users";
  }

  @Override
  protected String entity() {
    return "user";
  }

  @Override
  protected String expectedTitle() {
    return "Users";
  }

  public List<String> names() {
    return column("Name");
  }

  public List<String> emails() {
    return column("Email");
  }
}
