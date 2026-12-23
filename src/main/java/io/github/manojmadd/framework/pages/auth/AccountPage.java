package io.github.manojmadd.framework.pages.auth;

import io.github.manojmadd.framework.components.Header;
import io.github.manojmadd.framework.pages.base.BasePage;
import io.github.manojmadd.framework.utils.WaitUtils;
import org.openqa.selenium.By;

/** /account: landing page after login with tiles for favourites, profile, invoices, messages. */
public class AccountPage extends BasePage {

  private static final By TITLE = dataTest("page-title");
  private static final By FAVOURITES = dataTest("nav-favorites");
  private static final By PROFILE = dataTest("nav-profile");
  private static final By INVOICES = dataTest("nav-invoices");
  private static final By MESSAGES = dataTest("nav-messages");

  /** Angular renders the title after the route change; wait for it before asserting. */
  public AccountPage waitForLoaded() {
    WaitUtils.urlContains(driver, "/account");
    find(TITLE);
    return this;
  }

  public String pageTitle() {
    return text(TITLE);
  }

  public boolean isLoaded() {
    return currentUrl().contains("/account") && isDisplayed(TITLE);
  }

  public void openFavourites() {
    click(FAVOURITES);
  }

  public void openProfile() {
    click(PROFILE);
  }

  public void openInvoices() {
    click(INVOICES);
  }

  public void openMessages() {
    click(MESSAGES);
  }

  public Header header() {
    return new Header();
  }
}
