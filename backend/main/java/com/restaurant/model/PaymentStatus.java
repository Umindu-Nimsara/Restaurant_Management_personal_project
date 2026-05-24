package com.restaurant.model;

/**
 * Payment Status Enum
 * 
 * Represents the status of a payment to a supplier.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum PaymentStatus {
    /**
     * Payment is pending
     */
    PENDING,

    /**
     * Payment has been completed
     */
    PAID,

    /**
     * Payment is overdue
     */
    OVERDUE,

    /**
     * Payment has been cancelled
     */
    CANCELLED;

    /**
     * Check if payment is complete
     */
    public boolean isComplete() {
        return this == PAID;
    }

    /**
     * Get display name
     */
    public String getDisplayName() {
        return switch (this) {
            case PENDING -> "Pending";
            case PAID -> "Paid";
            case OVERDUE -> "Overdue";
            case CANCELLED -> "Cancelled";
        };
    }
}
