package com.restaurant.model;

/**
 * Special Occasion Enum
 *
 * Categorises the type of celebration for a restaurant reservation.
 * Used to trigger special handling (e.g. table decorations, complimentary
 * dessert).
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum SpecialOccasion {

    /** Guest's birthday celebration */
    BIRTHDAY,

    /** Wedding anniversary or relationship milestone */
    ANNIVERSARY,

    /** Corporate event, team dinner, or client entertainment */
    BUSINESS,

    /** Romantic dinner */
    DATE_NIGHT,

    /** Any other special occasion not covered above */
    OTHER;

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** True when the occasion warrants proactive special handling. */
    public boolean requiresSpecialHandling() {
        return this == BIRTHDAY || this == ANNIVERSARY;
    }

    public String getDisplayName() {
        return switch (this) {
            case BIRTHDAY -> "Birthday";
            case ANNIVERSARY -> "Anniversary";
            case BUSINESS -> "Business Event";
            case DATE_NIGHT -> "Date Night";
            case OTHER -> "Other";
        };
    }

    /** Returns a suggested decoration/preparation note for kitchen/floor staff. */
    public String getStaffNote() {
        return switch (this) {
            case BIRTHDAY -> "Arrange birthday candles and complimentary dessert";
            case ANNIVERSARY -> "Arrange flower arrangement and complimentary champagne";
            case BUSINESS -> "Ensure quiet corner table; privacy preferred";
            case DATE_NIGHT -> "Candlelit setup if available";
            case OTHER -> "Check occasion notes for special requirements";
        };
    }
}
