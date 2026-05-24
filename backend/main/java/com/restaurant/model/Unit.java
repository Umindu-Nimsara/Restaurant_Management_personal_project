package com.restaurant.model;

/**
 * Unit Enum
 * 
 * Measurement units for inventory ingredients.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum Unit {
    /**
     * Kilogram
     */
    KG("Kilogram", "kg"),

    /**
     * Gram
     */
    G("Gram", "g"),

    /**
     * Liter
     */
    L("Liter", "L"),

    /**
     * Milliliter
     */
    ML("Milliliter", "mL"),

    /**
     * Pieces/Units
     */
    PIECES("Pieces", "pcs");

    private final String displayName;
    private final String symbol;

    Unit(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
