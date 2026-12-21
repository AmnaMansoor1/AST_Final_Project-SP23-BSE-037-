package shop;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.Map;

public class Cart {

    private static final int MAX_QUANTITY_PER_PRODUCT = 10;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("5.00");
    private static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("50.00");
    private static final BigDecimal SAVE20_THRESHOLD = new BigDecimal("100.00");
    private static final BigDecimal SAVE10_MULTIPLIER = new BigDecimal("0.90");
    private static final BigDecimal SAVE20_MULTIPLIER = new BigDecimal("0.80");

    // 1. Product catalogue: product name -> unit price
    private static final Map<String, BigDecimal> CATALOGUE = Map.of(
            "Pen", new BigDecimal("2.00"),
            "Notebook", new BigDecimal("5.00"),
            "Backpack", new BigDecimal("40.00"),
            "Headphones", new BigDecimal("60.00")
    );

    // 2. Shopping cart: product name -> selected quantity
    private final Map<String, Integer> items = new LinkedHashMap<>();

    // Add a product to the cart or increase its existing quantity
    public void addItem(String productName, int quantity) {
        if (!CATALOGUE.containsKey(productName)) {
            throw new IllegalArgumentException("Product not found in catalogue: " + productName);
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }

        int currentQuantity = getQuantity(productName);
        int newQuantity = currentQuantity + quantity;
        if (newQuantity > MAX_QUANTITY_PER_PRODUCT) {
            throw new IllegalArgumentException(
                    "Maximum quantity of " + MAX_QUANTITY_PER_PRODUCT + " exceeded for " + productName
            );
        }

        items.put(productName, newQuantity);
    }

    // Remove a product completely from the cart
    public void removeItem(String productName) {
        items.remove(productName);
    }

    // Return the quantity of a product (0 if not in the cart)
    public int getQuantity(String productName) {
        return items.getOrDefault(productName, 0);
    }

    // Check whether a product exists in the cart
    public boolean containsItem(String productName) {
        return items.containsKey(productName);
    }

    // Calculate subtotal: sum of (price * quantity) for all items in the cart
    public BigDecimal getSubtotal() {
        BigDecimal subtotal = ZERO;
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            BigDecimal price = CATALOGUE.get(entry.getKey());
            BigDecimal quantity = BigDecimal.valueOf(entry.getValue());
            subtotal = subtotal.add(price.multiply(quantity));
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    // Calculate subtotal after applying a discount code
    public BigDecimal getDiscountedSubtotal(String discountCode) {
        BigDecimal subtotal = getSubtotal();

        if (discountCode == null || discountCode.isBlank()) {
            return subtotal;
        }

        if ("SAVE10".equals(discountCode)) {
            return subtotal.multiply(SAVE10_MULTIPLIER).setScale(2, RoundingMode.HALF_UP);
        }

        if ("SAVE20".equals(discountCode)) {
            if (subtotal.compareTo(SAVE20_THRESHOLD) >= 0) {
                return subtotal.multiply(SAVE20_MULTIPLIER).setScale(2, RoundingMode.HALF_UP);
            }
            return subtotal;
        }

        throw new IllegalArgumentException("Invalid code");
    }

    // Calculate shipping cost without a discount code
    public BigDecimal getShippingCost() {
        return getShippingCost(null);
    }
    // Calculate shipping cost based on the discounted subtotal
    public BigDecimal getShippingCost(String discountCode) {
        BigDecimal discountedSubtotal = getDiscountedSubtotal(discountCode);

        if (items.isEmpty()) {
            return ZERO;
        }


        if (discountedSubtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return ZERO;
        }

        return SHIPPING_FEE;
    }

    // Calculate final total without a discount code
    public BigDecimal getTotal() {
        return getTotal(null);
    }

    // Calculate final total: discountedSubtotal + shipping
    public BigDecimal getTotal(String discountCode) {
        BigDecimal discountedSubtotal = getDiscountedSubtotal(discountCode);
        BigDecimal shipping = getShippingCost(discountCode);
        return discountedSubtotal.add(shipping).setScale(2, RoundingMode.HALF_UP);
    }
}
