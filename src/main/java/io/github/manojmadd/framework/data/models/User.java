package io.github.manojmadd.framework.data.models;

/**
 * Registration / login data. Immutable; built by {@link
 * io.github.manojmadd.framework.data.builders.UserBuilder}.
 */
public record User(
    String firstName,
    String lastName,
    String dateOfBirth,
    String countryCode,
    String postalCode,
    String houseNumber,
    String street,
    String city,
    String state,
    String phone,
    String email,
    String password) {

  public String fullName() {
    return firstName + " " + lastName;
  }
}
