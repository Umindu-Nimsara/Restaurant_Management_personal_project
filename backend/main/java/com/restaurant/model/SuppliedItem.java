package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Supplied Item Embedded Document
 * 
 * Represents an item that a supplier provides to the restaurant.
 * This is an embedded document within the Supplier entity.
 * 
 * Features:
 * - Item identification (name, category)
 * - Pricing information
 * - Validation helpers
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuppliedItem {

    /**
     * Name of the supplied item
     * Example: "Fresh Tomatoes", "Chicken Breast", "Olive Oil"
     */
    private String itemName;

    /**
     * Category of the item
     * Example: "Vegetables", "Meat", "Dairy", "Spices", "Beverages"
     */
    private String category;

    /**
     * Price per unit (in currency)
     * The unit depends on the item (kg, liter, piece, etc.)
     */
    private BigDecimal pricePerUnit;

    /**
     * Unit of measurement (optional)
     * Example: "kg", "liter", "piece", "dozen"
     */
    private String unit;

    /**
     * Minimum order quantity (optional)
     */
    private Integer minimumOrderQuantity;

    /**
     * Check if item has valid pricing
     */
    public boolean hasValidPrice() {
        return pricePerUnit != null && pricePerUnit.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Get formatted price string
     */
    public String getFormattedPrice() {
        if (pricePerUnit == null) {
            return "N/A";
        }
        String unitStr = unit != null ? "/" + unit : "";
        return String.format("$%.2f%s", pricePerUnit, unitStr);
    }
}
