package io.github.manojmadd.tests.account;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.manojmadd.framework.data.builders.UserBuilder;
import io.github.manojmadd.framework.data.models.User;
import io.github.manojmadd.framework.pages.account.ProfilePage;
import io.github.manojmadd.framework.pages.auth.LoginPage;
import io.github.manojmadd.framework.pages.auth.RegisterPage;
import io.github.manojmadd.tests.base.BaseTest;
import org.testng.annotations.Test;

public class ProfileTests extends BaseTest {

  @Test(
      groups = {"regression", "account"},
      description = "Profile shows the data entered at registration")
  public void profileReflectsRegistration() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user).loginAs(user.email(), user.password());

    ProfilePage profile = new ProfilePage().open();

    assertThat(profile.firstName()).isEqualTo(user.firstName());
    assertThat(profile.lastName()).isEqualTo(user.lastName());
    assertThat(profile.email()).isEqualTo(user.email());
    assertThat(profile.phone()).isEqualTo(user.phone());
  }

  @Test(
      groups = {"regression", "account"},
      description = "Phone number can be updated")
  public void phoneCanBeUpdated() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user).loginAs(user.email(), user.password());

    ProfilePage profile = new ProfilePage().open().updatePhone("9000000001");

    assertThat(profile.alertText()).containsIgnoringCase("successfully updated");
    assertThat(new ProfilePage().open().phone()).isEqualTo("9000000001");
  }

  @Test(
      groups = {"regression", "account"},
      description = "Password change lets the user log in with the new password")
  public void passwordCanBeChanged() {
    User user = UserBuilder.aUser().build();
    new RegisterPage().open().register(user).loginAs(user.email(), user.password());
    String newPassword = user.password() + "x";

    ProfilePage profile = new ProfilePage().open().changePassword(user.password(), newPassword);
    assertThat(profile.alertText()).containsIgnoringCase("successfully");

    profile.header().signOut();
    assertThat(new LoginPage().open().loginAs(user.email(), newPassword).pageTitle())
        .isEqualTo("My account");
  }
}
