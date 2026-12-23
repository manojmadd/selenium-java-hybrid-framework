@cart @regression
Feature: Shopping cart
  The basket must always reconcile: one line, unit price, total.

  @smoke
  Scenario: Added product appears in the cart
    Given the customer has added the first in-stock product to the cart
    When the customer opens the cart
    Then the cart lists that product once at its unit price
