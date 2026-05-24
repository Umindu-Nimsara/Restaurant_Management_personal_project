package com.restaurant.model;

/**
 * Delivery Status Enum
 * 
 * Represents the status of a supplier delivery.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum DeliveryStatus {
    /**
     * Delivery is scheduled
     */
    SCHEDULED,

    /**
     * Delivery is in transit
     */
    IN_TRANSIT,

    /**
     * Delivery has been completed
     */
    DELIVERED,

    /**
     * Delivery was cancelled
     */
    CANCELLED,

    /**
     * Delivery is delayed
     */
    DELAYED;

    /**
     * Check if delivery is complete
     */
    public boolean isComplete() {
        return this == DELIVERED;
    }

    /**
     * Check if delivery is active
     */
    public boolean isActive() {
        return this == SCHEDULED || this == IN_TRANSIT || this == DELAYED;
    }

    /**
     * Get display name
     */
    public String getDisplayName() {
        return switch (this) {
            case SCHEDULED -> "Scheduled";
            case IN_TRANSIT -> "In Transit";
            case DELIVERED -> "Delivered";
            case CANCELLED -> "Cancelled";
            case DELAYED -> "Delayed";
        };
    }
}
