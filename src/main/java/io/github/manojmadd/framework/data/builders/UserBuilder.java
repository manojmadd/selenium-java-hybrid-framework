package io.github.manojmadd.framework.data.builders;

import io.github.manojmadd.framework.data.models.User;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import net.datafaker.Faker;

/**
 * Unique, valid users for registration tests. Email carries a short random suffix so parallel
 * threads and repeated runs never collide on the shared demo database. Defaults satisfy every
 * Toolshop validation rule; override a field to build a negative case.
 */
public final class UserBuilder {

  private static final Faker FAKER = new Faker(Locale.UK);

  private String firstName = lettersOnly(FAKER.name().firstName());
  private String lastName = lettersOnly(FAKER.name().lastName());
  private String dateOfBirth =
      LocalDate.now().minusYears(25 + FAKER.number().numberBetween(0, 30)).toString();
  private String countryCode = "IN";
  private String postalCode = String.valueOf(FAKER.number().numberBetween(110001, 899999));
  private String houseNumber = String.valueOf(FAKER.number().numberBetween(1, 250));
  private String street = FAKER.address().streetName();
  private String city = FAKER.address().city();
  private String state = FAKER.address().state();
  private String phone = "9" + FAKER.number().digits(9);
  private String email = "sel." + UUID.randomUUID().toString().substring(0, 8) + "@example.test";
  // Toolshop checks passwords against known breaches: a random body keeps every user unique
  private String password = "Sq#" + FAKER.regexify("[A-Za-z0-9]{10}") + "9x";

  private static String lettersOnly(String value) {
    String cleaned = value.replaceAll("[^A-Za-z]", "");
    return cleaned.isEmpty() ? "Test" : cleaned;
  }

  public static UserBuilder aUser() {
    return new UserBuilder();
  }

  public UserBuilder firstName(String v) {
    this.firstName = v;
    return this;
  }

  public UserBuilder lastName(String v) {
    this.lastName = v;
    return this;
  }

  public UserBuilder dateOfBirth(String v) {
    this.dateOfBirth = v;
    return this;
  }

  public UserBuilder countryCode(String v) {
    this.countryCode = v;
    return this;
  }

  public UserBuilder postalCode(String v) {
    this.postalCode = v;
    return this;
  }

  public UserBuilder houseNumber(String v) {
    this.houseNumber = v;
    return this;
  }

  public UserBuilder street(String v) {
    this.street = v;
    return this;
  }

  public UserBuilder city(String v) {
    this.city = v;
    return this;
  }

  public UserBuilder state(String v) {
    this.state = v;
    return this;
  }

  public UserBuilder phone(String v) {
    this.phone = v;
    return this;
  }

  public UserBuilder email(String v) {
    this.email = v;
    return this;
  }

  public UserBuilder password(String v) {
    this.password = v;
    return this;
  }

  public User build() {
    return new User(
        firstName,
        lastName,
        dateOfBirth,
        countryCode,
        postalCode,
        houseNumber,
        street,
        city,
        state,
        phone,
        email,
        password);
  }
}
