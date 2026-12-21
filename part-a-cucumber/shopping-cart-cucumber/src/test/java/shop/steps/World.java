package shop.steps;

import shop.Cart;

public class World {

    private Cart cart;
    private IllegalArgumentException lastException;
    private String discountCode;

    // Start a new scenario with fresh state
    public void startScenario() {
        cart = new Cart();
        lastException = null;
        discountCode = null;
    }

    // Clean up scenario data
    public void cleanUp() {
        cart = null;
        lastException = null;
        discountCode = null;
    }

    public Cart getCart() {
        return cart;
    }

    public void setCart(Cart cart) {
        this.cart = cart;
    }

    public IllegalArgumentException getLastException() {
        return lastException;
    }

    public void setLastException(IllegalArgumentException lastException) {
        this.lastException = lastException;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }
}
