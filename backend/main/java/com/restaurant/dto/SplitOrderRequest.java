package com.restaurant.dto;

import com.restaurant.model.OrderItem;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Split Order Request DTO
 * 
 * Two modes:
 * 1. Equal split: specify splitCount (divides total equally)
 * 2. Custom split: specify itemGroups (assigns items to each bill)
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SplitOrderRequest {

    /**
     * Number of equal splits (Mode 1)
     * Example: splitCount = 3 creates 3 equal bills
     */
    @Min(value = 2, message = "Split count must be at least 2")
    private Integer splitCount;

    /**
     * Custom item groups for each bill (Mode 2)
     * Example: [[item1, item2], [item3, item4]]
     * Creates 2 bills with specified items
     */
    private List<List<OrderItem>> itemGroups;

    /**
     * Reason for split (optional)
     */
    private String reason;

    /**
     * Username of person requesting split
     */
    private String requestedBy;

    /**
     * Check if this is an equal split
     */
    public boolean isEqualSplit() {
        return splitCount != null && splitCount >= 2;
    }

    /**
     * Check if this is a custom split
     */
    public boolean isCustomSplit() {
        return itemGroups != null && !itemGroups.isEmpty();
    }

    /**
     * Validate the request
     */
    public void validate() {
        if (!isEqualSplit() && !isCustomSplit()) {
            throw new IllegalArgumentException("Either splitCount or itemGroups must be provided");
        }

        if (isEqualSplit() && isCustomSplit()) {
            throw new IllegalArgumentException("Cannot specify both splitCount and itemGroups");
        }

        if (isCustomSplit() && itemGroups.size() < 2) {
            throw new IllegalArgumentException("Custom split must have at least 2 item groups");
        }
    }
}
