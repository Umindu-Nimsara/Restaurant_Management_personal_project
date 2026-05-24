package com.restaurant.model;

/**
 * Order Status Enum
 * 
 * Represents the lifecycle of an order in the restaurant.
 * 
 * Status Flow:
 * PENDING → COOKING → SERVED → PAID
 * ↓
 * CANCELLED (can cancel from PENDING or COOKING)
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum OrderStatus {

    /**
     * Order has been created but not yet sent to kitchen
     */
    PENDING("Pending", "Order is waiting to be processed"),

    /**
     * Order is being prepared in the kitchen
     */
    COOKING("Cooking", "Order is being prepared"),

    /**
     * Order has been served to the customer
     */
    SERVED("Served", "Order has been served to the table"),

    /**
     * Order has been paid for
     */
    PAID("Paid", "Order has been paid and completed"),

    /**
     * Order has been cancelled
     */
    CANCELLED("Cancelled", "Order has been cancelled");

    private final String displayName;
    private final String description;

    OrderStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Check if status transition is valid
     * 
     * @param newStatus the new status to transition to
     * @return true if transition is allowed
     */
    public boolean canTransitionTo(OrderStatus newStatus) {
        switch (this) {
            case PENDING:
                // PENDING can go to COOKING or CANCELLED
                return newStatus == COOKING || newStatus == CANCELLED;

            case COOKING:
                // COOKING can go to SERVED or CANCELLED
                return newStatus == SERVED || newStatus == CANCELLED;

            case SERVED:
                // SERVED can only go to PAID
                return newStatus == PAID;

            case PAID:
                // PAID is final, no transitions allowed
                return false;

            case CANCELLED:
                // CANCELLED is final, no transitions allowed
                return false;

            default:
                return false;
        }
    }
}
