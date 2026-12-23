@catalogue @regression
Feature: Find products
  Searching and filtering the catalogue (medicines and equipment in the healthcare mapping).

  Background:
    Given the shop home page is open

  @smoke
  Scenario: Search narrows the grid to matching products
    When the customer searches for "Pliers"
    Then every product shown contains "Pliers"
    And the result count line reports the products found for "Pliers"

  Scenario: Category filter narrows the grid
    When the customer filters by category "Hammer"
    Then every product shown contains "Hammer"
    And fewer products are shown than on the full first page
