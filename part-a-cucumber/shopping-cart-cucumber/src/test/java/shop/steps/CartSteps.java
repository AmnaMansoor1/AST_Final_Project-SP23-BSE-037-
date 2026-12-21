
package shop.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class CartSteps {

    private final World world;

    // Constructor injection: PicoContainer supplies World
    public CartSteps(World world) {
        this.world = world;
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
    @Then("the cart subtotal should be {double}")
    public void theCartSubtotalShouldBe(double expectedSubtotal) {
        assertAmountEquals(expectedSubtotal, world.getCart().getSubtotal());
    }

    // Then: Verify total
    @Then("the cart total should be {double}")
    public void theCartTotalShouldBe(double expectedTotal) {
        assertAmountEquals(expectedTotal, world.getCart().getTotal());
    }

    // Then: Verify shipping
    @Then("the shipping cost should be {double}")
    public void theShippingCostShouldBe(double expectedShipping) {
        assertAmountEquals(expectedShipping, world.getCart().getShippingCost());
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
    private void assertAmountEquals(double expected, BigDecimal actual) {

        BigDecimal expectedAmount = BigDecimal.valueOf(expected);

        assertEquals(
                0,
                expectedAmount.compareTo(actual),
                () -> "Expected amount " + expectedAmount + " but was " + actual
        );
    }
}
