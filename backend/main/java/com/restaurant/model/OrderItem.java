package com.restaurant.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * OrderItem Embedded Document
 * 
 * Represents an item within an order.
 * This is an embedded document and not a separate collection.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    /**
     * Reference to the menu item ID
     */
    @NotBlank(message = "Menu item ID is required")
    private String menuItemId;

    /**
     * Name of the menu item (denormalized for performance)
     */
    @NotBlank(message = "Menu item name is required")
    private String menuItemName;

    /**
     * Quantity ordered
     */
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be greater than zero")
    private Integer quantity;

    /**
     * Price per unit at the time of order
     * Stored to preserve historical pricing
     */
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than zero")
    private BigDecimal price;

    /**
     * Special instructions for this item (optional)
     */
    private String specialInstructions;

    /**
     * Calculate subtotal for this item
     * 
     * @return quantity * price
     */
    public BigDecimal getSubtotal() {
        if (quantity == null || price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
