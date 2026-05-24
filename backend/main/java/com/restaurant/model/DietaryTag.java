package com.restaurant.model;

/**
 * Dietary Tag Enum
 * 
 * Represents special dietary classifications for menu items.
 * Used for filtering and customer dietary preference matching.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum DietaryTag {
    /**
     * Suitable for vegans (no animal products)
     */
    VEGAN("Vegan"),

    /**
     * Suitable for vegetarians (no meat/fish)
     */
    VEGETARIAN("Vegetarian"),

    /**
     * Does not contain gluten
     */
    GLUTEN_FREE("Gluten Free"),

    /**
     * Does not contain dairy products
     */
    DAIRY_FREE("Dairy Free"),

    /**
     * Does not contain nuts
     */
    NUT_FREE("Nut Free"),

    /**
     * Low in calories
     */
    LOW_CALORIE("Low Calorie"),

    /**
     * Spicy food
     */
    SPICY("Spicy"),

    /**
     * Halal certified
     */
    HALAL("Halal"),

    /**
     * Kosher certified
     */
    KOSHER("Kosher"),

    /**
     * Organic ingredients
     */
    ORGANIC("Organic"),

    /**
     * Contains seafood
     */
    SEAFOOD("Seafood"),

    /**
     * High in protein
     */
    HIGH_PROTEIN("High Protein"),

    /**
     * Low in carbohydrates
     */
    LOW_CARB("Low Carb"),

    /**
     * Contains pork
     */
    CONTAINS_PORK("Contains Pork"),

    /**
     * Sugar-free or low sugar
     */
    SUGAR_FREE("Sugar Free");

    private final String displayName;

    DietaryTag(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
