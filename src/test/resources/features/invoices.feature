@account @regression
Feature: Invoices
  Order history: every completed order is listed with its total and payment method.

  Scenario: Completed order shows up under My invoices
    Given the customer is signed in
    And the customer has added the first in-stock product to the cart
    When the customer checks out paying by "cash-on-delivery"
    Then the invoice appears under My invoices with the cart total and payment method "Cash on Delivery"
