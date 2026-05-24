package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Delivery Item — embedded within SupplierDelivery
 *
 * Represents a single line-item inside a scheduled delivery.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryItem {

    /** Name of the item being delivered */
    private String itemName;

    /** Category (Produce, Dairy, Meat, etc.) */
    private String category;

    /** Ordered quantity */
    private Double quantity;

    /** Unit of measure: kg, litre, piece, etc. */
    private String unit;

    /** Expected unit price at time of scheduling (informational) */
    private BigDecimal unitPrice;

    /** Actual received quantity (filled on delivery confirmation) */
    private Double receivedQuantity;

    /** Flag whether this item has been fully received */
    public boolean isFullyReceived() {
        return receivedQuantity != null
                && quantity != null
                && receivedQuantity >= quantity;
    }
}
