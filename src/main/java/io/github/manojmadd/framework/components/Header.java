package io.github.manojmadd.framework.components;

import io.github.manojmadd.framework.pages.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;

/** Top navigation bar shared by every shop page. */
public class Header extends BasePage {

  private static final By HOME = dataTest("nav-home");
  private static final By CATEGORIES = dataTest("nav-categories");
  private static final By CONTACT = dataTest("nav-contact");
  private static final By SIGN_IN = dataTest("nav-sign-in");
  private static final By USER_MENU = dataTest("nav-menu");
  private static final By CART = dataTest("nav-cart");
  private static final By CART_QUANTITY = dataTest("cart-quantity");
  private static final By SIGN_OUT = dataTest("nav-sign-out");
  private static final By NAV_TOGGLER = By.cssSelector("button.navbar-toggler");

  /** On a narrow viewport Bootstrap collapses the navbar; expand it before touching its links. */
  private void expandIfCollapsed() {
    if (isDisplayed(NAV_TOGGLER) && !isDisplayed(HOME)) {
      click(NAV_TOGGLER);
      find(HOME);
    }
  }

  public void goHome() {
    expandIfCollapsed();
    click(HOME);
  }

  public void openCategories() {
    expandIfCollapsed();
    click(CATEGORIES);
  }

  public void goToContact() {
    expandIfCollapsed();
    click(CONTACT);
  }

  public void goToSignIn() {
    expandIfCollapsed();
    click(SIGN_IN);
  }

  public boolean isSignInVisible() {
    expandIfCollapsed();
    return isDisplayed(SIGN_IN);
  }

  /** Waits for the menu (rendered after the login response) instead of a single instant check. */
  public boolean isUserMenuVisible() {
    expandIfCollapsed();
    try {
      find(USER_MENU);
      return true;
    } catch (TimeoutException e) {
      return false;
    }
  }

  public String userMenuText() {
    expandIfCollapsed();
    return text(USER_MENU);
  }

  public void openCart() {
    expandIfCollapsed();
    click(CART);
  }

  public int cartQuantity() {
    return isDisplayed(CART_QUANTITY) ? Integer.parseInt(text(CART_QUANTITY)) : 0;
  }

  public void signOut() {
    expandIfCollapsed();
    click(USER_MENU);
    click(SIGN_OUT);
  }
}
