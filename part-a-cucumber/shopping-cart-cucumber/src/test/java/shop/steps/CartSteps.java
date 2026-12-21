
package shop.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.ParameterType;


import java.util.List;
import java.util.Map;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNull;

public class CartSteps {

    private final World world;

    // Constructor injection: PicoContainer supplies World
    public CartSteps(World world) {
        this.world = world;
    }
    @ParameterType("\\$\\d+\\.\\d{2}")
    public BigDecimal money(String amount) {

        String numericValue = amount.substring(1);

        return new BigDecimal(numericValue);
    }

    // Given: Verify that a fresh empty cart exists
    @Given("the cart is empty")
    public void theCartIsEmpty() {
        assertNotNull(world.getCart(), "Cart should have been initialised");

        assertEquals(
                0,
                world.getCart().getSubtotal().compareTo(BigDecimal.ZERO),
                "Cart should be empty"
        );
    }

    // When: Add an item
    @When("the customer adds {int} {string}")
    public void theCustomerAdds(int quantity, String productName) {
        world.getCart().addItem(productName, quantity);
    }

    // When: Remove an item
    @When("the customer removes {string}")
    public void theCustomerRemoves(String productName) {
        world.getCart().removeItem(productName);
    }

    // When: Attempt an invalid operation and capture the exception
    @When("the customer attempts to add {int} {string}")
    public void theCustomerAttemptsToAdd(int quantity, String productName) {

        world.setLastException(null);

        try {
            world.getCart().addItem(productName, quantity);
        } catch (IllegalArgumentException e) {
            world.setLastException(e);
        }
    }

    // Then: Verify item quantity
    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int expectedQuantity, String productName) {

        assertTrue(
                world.getCart().containsItem(productName),
                "Expected cart to contain " + productName
        );

        assertEquals(
                expectedQuantity,
                world.getCart().getQuantity(productName)
        );
    }

    // Then: Verify item is absent
    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String productName) {
        assertFalse(world.getCart().containsItem(productName));
    }

    // Then: Verify subtotal
    @Then("the cart subtotal should be {money}")
    public void theCartSubtotalShouldBe(BigDecimal expectedSubtotal) {

        BigDecimal actual = world.getCart().getSubtotal();

        assertMoneyEquals(expectedSubtotal, actual);
    }

    // Then: Verify total
    @Then("the cart total should be {money}")
    public void theCartTotalShouldBe(BigDecimal expectedTotal) {

        BigDecimal actual = world.getCart().getTotal();

        assertMoneyEquals(expectedTotal, actual);
    }

    // Then: Verify shipping
    @Then("the shipping cost should be {money}")
    public void theShippingCostShouldBe(BigDecimal expectedShipping) {

        BigDecimal actual = world.getCart().getShippingCost();

        assertMoneyEquals(expectedShipping, actual);
    }

    // Then: Verify exact exception message
    @Then("the last action should fail with {string}")
    public void theLastActionShouldFailWith(String expectedMessage) {

        assertNotNull(
                world.getLastException(),
                "Expected an exception to be thrown"
        );

        assertEquals(
                expectedMessage,
                world.getLastException().getMessage()
        );
    }

    // Helper method for BigDecimal comparisons
    // Helper method for BigDecimal comparisons
    private void assertMoneyEquals(BigDecimal expected, BigDecimal actual) {

        assertEquals(
                0,
                expected.compareTo(actual),
                () -> "Expected amount " + expected + " but was " + actual
        );
    }
    @Given("the cart contains {int} pens, {int} notebooks, {int} backpacks, and {int} headphones")
    public void theCartContainsProducts(
            int pens,
            int notebooks,
            int backpacks,
            int headphones) {

        if (pens > 0) {
            world.getCart().addItem("Pen", pens);
        }

        if (notebooks > 0) {
            world.getCart().addItem("Notebook", notebooks);
        }

        if (backpacks > 0) {
            world.getCart().addItem("Backpack", backpacks);
        }

        if (headphones > 0) {
            world.getCart().addItem("Headphones", headphones);
        }
    }

    @When("the customer applies discount code {string}")
    public void theCustomerAppliesDiscountCode(String code) {

        world.setLastException(null);

        // NONE represents no discount code
        String actualCode = "NONE".equalsIgnoreCase(code)
                ? null
                : code;

        world.setDiscountCode(actualCode);

        try {
            world.getCart().getDiscountedSubtotal(actualCode);

        } catch (IllegalArgumentException e) {
            world.setLastException(e);
        }
    }
    @Then("the shipping cost with the discount should be {string}")
    public void theShippingCostWithDiscountShouldBe(String expectedShipping) {

        // Invalid discount: shipping calculation is not applicable
        if ("N/A".equalsIgnoreCase(expectedShipping)) {

            assertNotNull(
                    world.getLastException(),
                    "Expected invalid discount code"
            );

            return;
        }

        assertNull(
                world.getLastException(),
                "Unexpected discount error"
        );

        BigDecimal expected = parseMoney(expectedShipping);

        BigDecimal actual = world.getCart()
                .getShippingCost(world.getDiscountCode());

        assertEquals(
                0,
                expected.compareTo(actual),
                "Shipping cost does not match"
        );
    }
    @Then("the discount error should be {string}")
    public void theDiscountErrorShouldBe(String expectedError) {

        if ("NONE".equalsIgnoreCase(expectedError)) {

            assertNull(
                    world.getLastException(),
                    "No exception should have occurred"
            );

        } else {

            assertNotNull(
                    world.getLastException(),
                    "An exception was expected"
            );

            assertEquals(
                    expectedError,
                    world.getLastException().getMessage(),
                    "Exception message does not match"
            );
        }
    }
    @Then("the discounted subtotal should be {string}")
    public void theDiscountedSubtotalShouldBe(String expectedSubtotal) {

        if ("N/A".equalsIgnoreCase(expectedSubtotal)) {

            assertNotNull(
                    world.getLastException(),
                    "Expected invalid discount code"
            );

            return;
        }

        assertNull(
                world.getLastException(),
                "No discount error was expected"
        );

        BigDecimal expected = parseMoney(expectedSubtotal);

        BigDecimal actual = world.getCart()
                .getDiscountedSubtotal(world.getDiscountCode());

        assertEquals(
                0,
                expected.compareTo(actual),
                "Discounted subtotal does not match"
        );
    }
    private BigDecimal parseMoney(String amount) {

        String numericValue = amount.replace("$", "").trim();

        return new BigDecimal(numericValue);
    }

    @When("the customer adds these items:")
    public void theCustomerAddsTheseItems(DataTable dataTable) {

        // Convert the Gherkin table into a list of maps
        List<Map<String, String>> rows =
                dataTable.asMaps(String.class, String.class);

        // Process every row in the table
        for (Map<String, String> row : rows) {

            // Read product name
            String item = row.get("item").trim();

            // Read and convert quantity into an integer
            int quantity = Integer.parseInt(row.get("quantity").trim());

            // Add the product to the shared shopping cart
            world.getCart().addItem(item, quantity);
        }
    }

}
