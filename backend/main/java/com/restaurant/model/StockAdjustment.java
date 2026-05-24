package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Stock Adjustment
 * 
 * Embedded document tracking stock changes for an ingredient.
 * Records all additions and removals with timestamps and reasons.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockAdjustment {

    /**
     * Type of adjustment
     */
    public enum AdjustmentType {
        ADDITION, // Stock added (purchase, delivery)
        REMOVAL, // Stock removed (usage, waste)
        CORRECTION // Manual correction
    }

    /**
     * Type of adjustment (ADDITION, REMOVAL, CORRECTION)
     */
    private AdjustmentType type;

    /**
     * Quantity adjusted (positive or negative)
     */
    private Double quantity;

    /**
     * Quantity before adjustment
     */
    private Double previousQuantity;

    /**
     * Quantity after adjustment
     */
    private Double newQuantity;

    /**
     * Reason for adjustment
     */
    private String reason;

    /**
     * User who made the adjustment
     */
    private String adjustedBy;

    /**
     * Timestamp of adjustment
     */
    private LocalDateTime adjustedAt;

    /**
     * Create a stock adjustment entry
     * 
     * @param type             Type of adjustment
     * @param quantity         Quantity changed
     * @param previousQuantity Quantity before change
     * @param newQuantity      Quantity after change
     * @param reason           Reason for adjustment
     * @param adjustedBy       User making adjustment
     */
    public StockAdjustment(AdjustmentType type, Double quantity, Double previousQuantity,
            Double newQuantity, String reason, String adjustedBy) {
        this.type = type;
        this.quantity = quantity;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.reason = reason;
        this.adjustedBy = adjustedBy;
        this.adjustedAt = LocalDateTime.now();
    }
}
