@auth @regression
Feature: Customer sign in
  Patients sign in to see orders, prescriptions and refills.
  Every scenario registers its own customer: the shared demo account locks after three wrong passwords.

  Background:
    Given a registered customer

  @smoke
  Scenario: Registered customer signs in
    When the customer signs in with the right password
    Then the account page greets the customer by name

  Scenario: Wrong password is rejected with a generic message
    When the customer signs in with password "definitely-wrong"
    Then the login error "Invalid email or password" is shown
