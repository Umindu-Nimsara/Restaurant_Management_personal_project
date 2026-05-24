package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Ingredient Entity
 * 
 * Represents an inventory ingredient with quantity tracking,
 * low-stock alerts, and expiry management.
 * 
 * Features:
 * - Quantity tracking with units
 * - Minimum level alerts
 * - Expiry date tracking
 * - Stock adjustment history
 * - Automatic timestamps
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ingredients")
public class Ingredient {

    /**
     * Unique identifier
     */
    @Id
    private String id;

    /**
     * Ingredient name
     * Required, 2-100 characters
     */
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Indexed
    private String name;

    /**
     * Current quantity in stock
     * Must be non-negative
     */
    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.0", message = "Quantity cannot be negative")
    private Double quantity;

    /**
     * Unit of measurement
     * Required (KG, G, L, ML, PIECES)
     */
    @NotNull(message = "Unit is required")
    private Unit unit;

    /**
     * Minimum stock level for alerts
     * When quantity < minimumLevel, triggers low-stock alert
     */
    @NotNull(message = "Minimum level is required")
    @DecimalMin(value = "0.0", message = "Minimum level cannot be negative")
    private Double minimumLevel;

    /**
     * Expiry date of the ingredient
     * Optional - some ingredients don't expire
     */
    private LocalDate expiryDate;

    /**
     * Category of ingredient
     * Example: "Vegetables", "Dairy", "Meat", "Spices"
     */
    @Size(max = 50, message = "Category must not exceed 50 characters")
    private String category;

    /**
     * Supplier name
     */
    @Size(max = 100, message = "Supplier name must not exceed 100 characters")
    private String supplier;

    /**
     * Cost per unit
     */
    @DecimalMin(value = "0.0", message = "Cost cannot be negative")
    private Double costPerUnit;

    /**
     * Storage location
     * Example: "Freezer A", "Pantry B", "Cool Storage"
     */
    @Size(max = 50, message = "Storage location must not exceed 50 characters")
    private String storageLocation;

    /**
     * Additional notes
     */
    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    /**
     * Stock adjustment history
     * List of all additions/removals
     */
    private List<StockAdjustment> stockHistory = new ArrayList<>();

    /**
     * Waste records
     * List of all waste incidents
     */
    private List<WasteRecord> wasteRecords = new ArrayList<>();

    /**
     * Timestamp when ingredient was created
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Timestamp when ingredient was last updated
     */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Check if ingredient is low on stock
     * 
     * @return true if quantity is below minimum level
     */
    public boolean isLowStock() {
        return quantity != null && minimumLevel != null && quantity < minimumLevel;
    }

    /**
     * Check if ingredient is expired
     * 
     * @return true if expiry date has passed
     */
    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    /**
     * Check if ingredient is expiring soon (within days)
     * 
     * @param days Number of days to check
     * @return true if expiry date is within the specified days
     */
    public boolean isExpiringSoon(int days) {
        if (expiryDate == null)
            return false;
        LocalDate threshold = LocalDate.now().plusDays(days);
        return expiryDate.isBefore(threshold) || expiryDate.isEqual(threshold);
    }

    /**
     * Get days until expiry
     * 
     * @return Number of days until expiry (negative if expired)
     */
    public long getDaysUntilExpiry() {
        if (expiryDate == null)
            return Long.MAX_VALUE;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    /**
     * Calculate total stock value
     * 
     * @return Total value (quantity * costPerUnit)
     */
    public Double getTotalValue() {
        if (quantity == null || costPerUnit == null)
            return 0.0;
        return quantity * costPerUnit;
    }

    /**
     * Get stock status
     * 
     * @return Status string (CRITICAL, LOW, ADEQUATE, OVERSTOCKED)
     */
    public String getStockStatus() {
        if (quantity == null || minimumLevel == null)
            return "UNKNOWN";

        double threshold = minimumLevel * 0.5; // Critical at 50% of minimum

        if (quantity <= threshold)
            return "CRITICAL";
        if (quantity < minimumLevel)
            return "LOW";
        if (quantity >= minimumLevel * 3)
            return "OVERSTOCKED";
        return "ADEQUATE";
    }

    /**
     * Add stock adjustment to history
     * 
     * @param adjustment Stock adjustment entry
     */
    public void addStockAdjustment(StockAdjustment adjustment) {
        if (stockHistory == null) {
            stockHistory = new ArrayList<>();
        }
        stockHistory.add(adjustment);
    }

    /**
     * Adjust stock quantity and record in history
     * 
     * @param adjustmentType Type of adjustment
     * @param quantityChange Amount to add (positive) or remove (negative)
     * @param reason         Reason for adjustment
     * @param adjustedBy     User making adjustment
     */
    public void adjustStock(StockAdjustment.AdjustmentType adjustmentType,
            Double quantityChange, String reason, String adjustedBy) {
        Double previousQty = this.quantity;

        if (adjustmentType == StockAdjustment.AdjustmentType.ADDITION) {
            this.quantity += Math.abs(quantityChange);
        } else if (adjustmentType == StockAdjustment.AdjustmentType.REMOVAL) {
            this.quantity -= Math.abs(quantityChange);
            if (this.quantity < 0)
                this.quantity = 0.0;
        } else {
            this.quantity = quantityChange; // CORRECTION sets exact value
        }

        StockAdjustment adjustment = new StockAdjustment(
                adjustmentType,
                quantityChange,
                previousQty,
                this.quantity,
                reason,
                adjustedBy);

        addStockAdjustment(adjustment);
    }

    /**
     * Format ingredient display
     * 
     * @return Formatted string with name, quantity, and unit
     */
    public String getDisplayString() {
        return String.format("%s: %.2f %s", name, quantity, unit.getSymbol());
    }

    /**
     * Add waste record to history
     * 
     * @param wasteRecord Waste record entry
     */
    public void addWasteRecord(WasteRecord wasteRecord) {
        if (wasteRecords == null) {
            wasteRecords = new ArrayList<>();
        }
        wasteRecords.add(wasteRecord);
    }

    /**
     * Record waste and adjust stock
     * 
     * @param type       Waste type
     * @param quantity   Quantity wasted
     * @param reason     Reason for waste
     * @param reportedBy Person reporting
     * @param notes      Additional notes
     */
    public void recordWaste(WasteRecord.WasteType type, Double quantity,
            String reason, String reportedBy, String notes) {
        // Calculate cost of waste
        Double costOfWaste = (costPerUnit != null) ? quantity * costPerUnit : 0.0;

        // Create waste record
        WasteRecord wasteRecord = new WasteRecord(
                type, quantity, reason, costOfWaste, reportedBy, notes);
        addWasteRecord(wasteRecord);

        // Adjust stock (reduce quantity)
        adjustStock(StockAdjustment.AdjustmentType.REMOVAL, quantity,
                "Waste - " + reason, reportedBy);
    }

    /**
     * Get total waste quantity
     * 
     * @return Total quantity wasted
     */
    public Double getTotalWaste() {
        if (wasteRecords == null || wasteRecords.isEmpty()) {
            return 0.0;
        }
        return wasteRecords.stream()
                .mapToDouble(WasteRecord::getQuantity)
                .sum();
    }

    /**
     * Get total cost of waste
     * 
     * @return Total cost of all waste
     */
    public Double getTotalWasteCost() {
        if (wasteRecords == null || wasteRecords.isEmpty()) {
            return 0.0;
        }
        return wasteRecords.stream()
                .mapToDouble(wr -> wr.getCostOfWaste() != null ? wr.getCostOfWaste() : 0.0)
                .sum();
    }
}
