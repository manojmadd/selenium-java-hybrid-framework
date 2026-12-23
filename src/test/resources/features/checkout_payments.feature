@checkout @payments @regression
Feature: Checkout and payment
  A signed-in customer completes an order with each supported payment method.

  Background:
    Given the customer is signed in
    And the customer has added the first in-stock product to the cart

  Scenario Outline: Order is paid by <method>
    When the customer checks out paying by "<method>"
    Then an invoice number is issued

    Examples:
      | method           |
      | cash-on-delivery |
      | credit-card      |
      | bank-transfer    |
