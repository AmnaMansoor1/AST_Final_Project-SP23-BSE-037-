package shop.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import shop.Cart;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CartSteps {

    private Cart cart;
    private Exception lastException;

    @Given("the cart is empty")
    public void theCartIsEmpty() {
        cart = new Cart();
        lastException = null;
    }

    @When("the customer adds {int} {string}")
    public void theCustomerAdds(int quantity, String productName) {
        cart.addItem(productName, quantity);
    }

    @When("the customer removes {string}")
    public void theCustomerRemoves(String productName) {
        cart.removeItem(productName);
    }

    @When("the customer attempts to add {int} {string}")
    public void theCustomerAttemptsToAdd(int quantity, String productName) {
        try {
            cart.addItem(productName, quantity);
            lastException = null;
        } catch (IllegalArgumentException e) {
            lastException = e;
        }
    }

    @Then("the cart should contain {int} {string}")
    public void theCartShouldContain(int expectedQuantity, String productName) {
        assertTrue(cart.containsItem(productName), "Expected cart to contain " + productName);
        assertEquals(expectedQuantity, cart.getQuantity(productName));
    }

    @Then("the cart should not contain {string}")
    public void theCartShouldNotContain(String productName) {
        assertFalse(cart.containsItem(productName), "Expected cart not to contain " + productName);
    }

    @Then("the cart subtotal should be {double}")
    public void theCartSubtotalShouldBe(double expectedSubtotal) {
        assertAmountEquals(expectedSubtotal, cart.getSubtotal());
    }

    @Then("the cart total should be {double}")
    public void theCartTotalShouldBe(double expectedTotal) {
        assertAmountEquals(expectedTotal, cart.getTotal());
    }

    @Then("the shipping cost should be {double}")
    public void theShippingCostShouldBe(double expectedShipping) {
        assertAmountEquals(expectedShipping, cart.getShippingCost());
    }

    @Then("the last action should fail with {string}")
    public void theLastActionShouldFailWith(String expectedMessage) {
        assertNotNull(lastException, "Expected an exception to be thrown");
        assertEquals(expectedMessage, lastException.getMessage());
    }

    private void assertAmountEquals(double expected, BigDecimal actual) {
        BigDecimal expectedAmount = BigDecimal.valueOf(expected);
        assertEquals(0, expectedAmount.compareTo(actual),
                () -> "Expected amount " + expectedAmount + " but was " + actual);
    }
}
