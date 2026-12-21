
Feature: Shopping Cart

  As a customer
  I want to manage my shopping cart
  So that I can purchase products correctly


  Scenario: Add one item to the cart
    Given the cart is empty
    When the customer adds 1 "Pen"
    Then the cart should contain 1 "Pen"


  Scenario: Add the same item twice
    Given the cart is empty
    When the customer adds 1 "Pen"
    And the customer adds 2 "Pen"
    Then the cart should contain 3 "Pen"


  Scenario: Remove an item from the cart
    Given the cart is empty
    When the customer adds 1 "Pen"
    And the customer adds 1 "Notebook"
    And the customer removes "Pen"
    Then the cart should not contain "Pen"
    And the cart should contain 1 "Notebook"


  Scenario: Empty cart has zero total
    Given the cart is empty
    Then the cart total should be 0.00


  Scenario: Calculate subtotal of mixed items
    Given the cart is empty
    When the customer adds 2 "Pen"
    And the customer adds 1 "Notebook"
    And the customer adds 1 "Backpack"
    Then the cart subtotal should be 49.00


  Scenario: Charge shipping for a small order
    Given the cart is empty
    When the customer adds 2 "Pen"
    Then the shipping cost should be 5.00


  Scenario: Give free shipping for an eligible order
    Given the cart is empty
    When the customer adds 2 "Backpack"
    Then the shipping cost should be 0.00


  Scenario: Reject zero quantity
    Given the cart is empty
    When the customer attempts to add 0 "Pen"
    Then the last action should fail with "Quantity must be at least 1"


  Scenario: Reject quantity above ten
    Given the cart is empty
    When the customer adds 10 "Pen"
    And the customer attempts to add 1 "Pen"
    Then the last action should fail with "Maximum quantity of 10 exceeded for Pen"


  Scenario: Removed item must not appear in the cart
    Given the cart is empty
    When the customer adds 1 "Pen"
    And the customer removes "Pen"
    Then the cart should not contain "Pen"
