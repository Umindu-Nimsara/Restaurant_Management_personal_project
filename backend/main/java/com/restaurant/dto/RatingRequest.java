package com.restaurant.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Rating Request DTO
 *
 * Payload for PATCH /api/suppliers/{id}/rating
 *
 * Each dimension is on a 1.0 – 5.0 scale (half-star precision supported).
 * averageRating is computed server-side and NOT accepted from the client.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
public class RatingRequest {

    /**
     * Quality of goods / produce delivered.
     * 1 = very poor, 5 = excellent.
     */
    @NotNull(message = "qualityRating is required")
    @DecimalMin(value = "1.0", message = "qualityRating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "qualityRating must be at most 5.0")
    private BigDecimal qualityRating;

    /**
     * Timeliness – delivers on time, follows schedule.
     */
    @NotNull(message = "timelinessRating is required")
    @DecimalMin(value = "1.0", message = "timelinessRating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "timelinessRating must be at most 5.0")
    private BigDecimal timelinessRating;

    /**
     * Price competitiveness vs. market.
     */
    @NotNull(message = "priceRating is required")
    @DecimalMin(value = "1.0", message = "priceRating must be at least 1.0")
    @DecimalMax(value = "5.0", message = "priceRating must be at most 5.0")
    private BigDecimal priceRating;

    /** Optional free-text comment for this review */
    private String comment;

    // ── Getters & Setters ────────────────────────────────────────────────────

    public BigDecimal getQualityRating() {
        return qualityRating;
    }

    public void setQualityRating(BigDecimal qualityRating) {
        this.qualityRating = qualityRating;
    }

    public BigDecimal getTimelinessRating() {
        return timelinessRating;
    }

    public void setTimelinessRating(BigDecimal timelinessRating) {
        this.timelinessRating = timelinessRating;
    }

    public BigDecimal getPriceRating() {
        return priceRating;
    }

    public void setPriceRating(BigDecimal priceRating) {
        this.priceRating = priceRating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
