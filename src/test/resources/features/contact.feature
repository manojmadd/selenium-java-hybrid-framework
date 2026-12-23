@support @regression
Feature: Support ticket
  Guests can raise a support request from the contact form.

  Scenario: Guest sends a return request
    When a guest sends a "return" message of at least 50 characters
    Then the shop thanks the guest for the message
