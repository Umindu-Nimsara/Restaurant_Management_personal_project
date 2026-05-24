package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity
 * 
 * Represents a customer order in the restaurant.
 * 
 * Features:
 * - Automatic total amount calculation
 * - Status tracking with validation
 * - Embedded order items
 * - Automatic timestamps
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "orders")
public class Order {

    /**
     * Unique identifier
     */
    @Id
    private String id;

    /**
     * Table number where the order is placed
     */
    private Integer tableNumber;

    /**
     * Username of the waiter who created the order
     */
    private String waiterUsername;

    /**
     * List of items in the order
     */
    private List<OrderItem> items = new ArrayList<>();

    /**
     * Current status of the order
     */
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * Total amount for the order
     * Automatically calculated from items
     */
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /**
     * Customer name (optional)
     */
    private String customerName;

    /**
     * Additional notes for the order
     */
    private String notes;

    /**
     * Timestamp when order was created
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Timestamp when order was last updated
     */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Status change history (optional for tracking)
     */
    private List<StatusChange> statusHistory = new ArrayList<>();

    /**
     * Calculate and update total amount from items
     */
    public void calculateTotalAmount() {
        if (items == null || items.isEmpty()) {
            this.totalAmount = BigDecimal.ZERO;
            return;
        }

        this.totalAmount = items.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Add an item to the order
     * 
     * @param item the order item to add
     */
    public void addItem(OrderItem item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.add(item);
        calculateTotalAmount();
    }

    /**
     * Remove an item from the order
     * 
     * @param index the index of the item to remove
     */
    public void removeItem(int index) {
        if (this.items != null && index >= 0 && index < this.items.size()) {
            this.items.remove(index);
            calculateTotalAmount();
        }
    }

    /**
     * Check if order can be modified
     * Only PENDING orders can be modified
     * 
     * @return true if order can be modified
     */
    public boolean canBeModified() {
        return this.status == OrderStatus.PENDING;
    }

    /**
     * Check if order can be cancelled
     * Can cancel PENDING or COOKING orders
     * 
     * @return true if order can be cancelled
     */
    public boolean canBeCancelled() {
        return this.status == OrderStatus.PENDING || this.status == OrderStatus.COOKING;
    }

    /**
     * Update status with validation
     * 
     * @param newStatus the new status
     * @throws IllegalStateException if transition is not allowed
     */
    public void updateStatus(OrderStatus newStatus, String changedBy) {
        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    String.format("Cannot transition from %s to %s", this.status, newStatus));
        }

        // Record status change
        if (this.statusHistory == null) {
            this.statusHistory = new ArrayList<>();
        }
        this.statusHistory.add(new StatusChange(this.status, newStatus, changedBy, LocalDateTime.now()));

        this.status = newStatus;
    }

    /**
     * Inner class for tracking status changes
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusChange {
        private OrderStatus fromStatus;
        private OrderStatus toStatus;
        private String changedBy;
        private LocalDateTime changedAt;
    }
}
