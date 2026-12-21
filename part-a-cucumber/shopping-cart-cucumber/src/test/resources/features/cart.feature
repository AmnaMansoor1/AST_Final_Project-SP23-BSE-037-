@regression
Feature: Shopping Cart

  As a customer
  I want to manage my shopping cart
  So that I can purchase products correctly

  Background:
    Given the cart is empty

  @smoke
  Scenario: Add one item to the cart
    When the customer adds 1 "Pen"
    Then the cart should contain 1 "Pen"


  Scenario: Add the same item twice

    When the customer adds 1 "Pen"
    And the customer adds 2 "Pen"
    Then the cart should contain 3 "Pen"

  @smoke
  Scenario: Remove an item from the cart

    When the customer adds 1 "Pen"
    And the customer adds 1 "Notebook"
    And the customer removes "Pen"
    Then the cart should not contain "Pen"
    And the cart should contain 1 "Notebook"


  Scenario: Empty cart has zero total
    Then the cart total should be $0.00

  @smoke
  Scenario: Calculate subtotal of mixed items
    When the customer adds 2 "Pen"
    And the customer adds 1 "Notebook"
    And the customer adds 1 "Backpack"
    Then the cart subtotal should be $49.00


  Scenario: Charge shipping for a small order
    When the customer adds 2 "Pen"
    Then the shipping cost should be $5.00


  Scenario: Give free shipping for an eligible order
    When the customer adds 2 "Backpack"
    Then the shipping cost should be $0.00

  @negative
  Scenario: Reject zero quantity
    When the customer attempts to add 0 "Pen"
    Then the last action should fail with "Quantity must be at least 1"

  @negative
  Scenario: Reject quantity above ten
    When the customer adds 10 "Pen"
    And the customer attempts to add 1 "Pen"
    Then the last action should fail with "Maximum quantity of 10 exceeded for Pen"

  @negative
  Scenario: Removed item must not appear in the cart
    When the customer adds 1 "Pen"
    And the customer removes "Pen"
    Then the cart should not contain "Pen"

  Scenario Outline: Apply discount codes and calculate shipping

    Given the cart contains <pens> pens, <notebooks> notebooks, <backpacks> backpacks, and <headphones> headphones
    When the customer applies discount code "<code>"
    Then the discounted subtotal should be "<expectedDiscountedSubtotal>"
    And the shipping cost with the discount should be "<expectedShipping>"
    And the discount error should be "<expectedError>"

    Examples:
      | pens | notebooks | backpacks | headphones | code    | expectedDiscountedSubtotal | expectedShipping | expectedError |
      | 0    | 2         | 1         | 0          | SAVE10  | $45.00                      | $5.00            | NONE          |
      | 0    | 0         | 0         | 1          | SAVE10  | $54.00                      | $0.00            | NONE          |
      | 7    | 1         | 2         | 0          | SAVE20  | $99.00                      | $0.00            | NONE          |
      | 0    | 0         | 1         | 1          | SAVE20  | $80.00                      | $0.00            | NONE          |
      | 0    | 2         | 1         | 0          | INVALID | N/A                         | N/A              | Invalid code  |
      | 2    | 1         | 1         | 0          | NONE    | $49.00                      | $5.00            | NONE          |
      | 0    | 2         | 1         | 0          | NONE    | $50.00                      | $0.00            | NONE          |

  @smoke @regression
  Scenario: Add multiple products using a data table

    When the customer adds these items:
      | item     | quantity |
      | Pen      | 2        |
      | Notebook | 1        |
      | Backpack | 1        |

    Then the cart subtotal should be $49.00
