package io.github.manojmadd.tests.account;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.account.FavouritesPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;
import io.github.manojmadd.framework.pages.shop.HomePage;
import io.github.manojmadd.framework.pages.shop.ProductDetailPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

/** Uses a freshly registered user so the shared demo customer's favourites are never touched. */
public class FavouritesTests extends BaseTest {

  private User registerAndLogin() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user).loginAs(user.email(), user.password());
    return user;
  }

  @Test(
      groups = {"regression", "account"},
      description = "Favourite from the detail page appears on the favourites page")
  public void addedFavouriteIsListed() {
    registerAndLogin();
    ProductDetailPage detail = new HomePage().open().openFirstProduct();
    String name = detail.name();
    detail.addToFavourites();
    assertThat(detail.toastText()).contains("Product added to your favorites list");

    FavouritesPage favourites = new FavouritesPage().open();

    assertThat(favourites.productNames()).containsExactly(name);
  }

  @Test(
      groups = {"regression", "account"},
      description = "Adding the same product twice is refused")
  public void duplicateFavouriteIsRefused() {
    registerAndLogin();
    ProductDetailPage detail = new HomePage().open().openFirstProduct().addToFavourites();
    detail.toast().waitUntilGone();
    detail.addToFavourites();

    assertThat(detail.toastText()).contains("already in your favorites");
  }

  @Test(
      groups = {"regression", "account"},
      description = "Removing a favourite empties the list")
  public void removedFavouriteDisappears() {
    registerAndLogin();
    ProductDetailPage detail = new HomePage().open().openFirstProduct().addToFavourites();
    String name = detail.name();

    FavouritesPage favourites = new FavouritesPage().open().remove(name);

    assertThat(favourites.count()).isZero();
  }
}
