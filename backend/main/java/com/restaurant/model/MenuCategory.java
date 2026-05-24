package com.restaurant.model;

/**
 * Menu Category Enum
 * 
 * Defines the different categories for menu items in the restaurant.
 * Used for organizing and filtering menu items.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum MenuCategory {
    /**
     * Appetizers and starters
     * Example: French Fries, Garlic Bread, Soup
     */
    STARTERS("Starters"),

    /**
     * Main course dishes
     * Example: Pizza, Pasta, Burgers, Rice dishes
     */
    MAIN_COURSE("Main Course"),

    /**
     * Drinks and beverages
     * Example: Soft drinks, Juices, Coffee, Tea
     */
    BEVERAGES("Beverages"),

    /**
     * Desserts and sweets
     * Example: Ice cream, Cakes, Puddings
     */
    DESSERTS("Desserts");

    private final String displayName;

    MenuCategory(String displayName) {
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
