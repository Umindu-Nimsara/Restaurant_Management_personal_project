package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Price History Entry
 * 
 * Embedded document tracking price changes for a menu item.
 * Maintains historical pricing data for analytics and auditing.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceHistory {

    /**
     * Previous price before the change
     */
    private BigDecimal oldPrice;

    /**
     * New price after the change
     */
    private BigDecimal newPrice;

    /**
     * Timestamp when price was changed
     */
    private LocalDateTime changedAt;

    /**
     * Username or ID of person who changed the price
     */
    private String changedBy;

    /**
     * Optional reason for price change
     */
    private String reason;

    /**
     * Calculate price change amount
     * 
     * @return Difference between new and old price
     */
    public BigDecimal getPriceChange() {
        if (oldPrice == null || newPrice == null) {
            return BigDecimal.ZERO;
        }
        return newPrice.subtract(oldPrice);
    }

    /**
     * Calculate price change percentage
     * 
     * @return Percentage change
     */
    public Double getPriceChangePercentage() {
        if (oldPrice == null || newPrice == null || oldPrice.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return getPriceChange()
                .divide(oldPrice, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .doubleValue();
    }

    /**
     * Check if price increased
     * 
     * @return true if new price is higher than old price
     */
    public boolean isPriceIncrease() {
        return getPriceChange().compareTo(BigDecimal.ZERO) > 0;
    }
}
