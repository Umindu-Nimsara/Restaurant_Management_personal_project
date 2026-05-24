package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Waste Record
 * 
 * Embedded document tracking ingredient waste.
 * Records all waste incidents with quantity, reason, and timestamp.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WasteRecord {

    /**
     * Type of waste
     */
    public enum WasteType {
        SPOILAGE, // Item spoiled/expired
        DAMAGE, // Damaged during handling
        SPILLAGE, // Spilled/dropped
        OVER_PREP, // Over-preparation
        QUALITY, // Quality issues
        OTHER // Other reasons
    }

    /**
     * Type of waste
     */
    private WasteType type;

    /**
     * Quantity wasted
     */
    private Double quantity;

    /**
     * Reason for waste
     */
    private String reason;

    /**
     * Cost of wasted items (quantity × unit cost)
     */
    private Double costOfWaste;

    /**
     * Person who reported the waste
     */
    private String reportedBy;

    /**
     * Timestamp when waste occurred
     */
    private LocalDateTime wasteDate;

    /**
     * Additional notes
     */
    private String notes;

    /**
     * Create a waste record
     * 
     * @param type        Type of waste
     * @param quantity    Quantity wasted
     * @param reason      Reason for waste
     * @param costOfWaste Cost of waste
     * @param reportedBy  Person reporting
     * @param notes       Additional notes
     */
    public WasteRecord(WasteType type, Double quantity, String reason,
            Double costOfWaste, String reportedBy, String notes) {
        this.type = type;
        this.quantity = quantity;
        this.reason = reason;
        this.costOfWaste = costOfWaste;
        this.reportedBy = reportedBy;
        this.notes = notes;
        this.wasteDate = LocalDateTime.now();
    }
}
