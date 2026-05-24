package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Nutrition Information
 * 
 * Embedded document containing nutritional data for a menu item.
 * Helps customers make informed dietary choices.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NutritionInfo {

    /**
     * Calories per serving
     */
    private Integer calories;

    /**
     * Protein in grams
     */
    private Double protein;

    /**
     * Carbohydrates in grams
     */
    private Double carbohydrates;

    /**
     * Fat in grams
     */
    private Double fat;

    /**
     * Fiber in grams
     */
    private Double fiber;

    /**
     * Sugar in grams
     */
    private Double sugar;

    /**
     * Sodium in milligrams
     */
    private Double sodium;

    /**
     * List of allergens present in the dish
     * Example: "Peanuts", "Dairy", "Eggs", "Shellfish"
     */
    private List<String> allergens;

    /**
     * Dietary tags for filtering
     * Example: VEGAN, GLUTEN_FREE, HALAL
     */
    private List<DietaryTag> dietaryTags;

    /**
     * Additional nutritional notes
     */
    private String notes;

    /**
     * Constructor with essential nutrition data
     */
    public NutritionInfo(Integer calories, List<String> allergens, List<DietaryTag> dietaryTags) {
        this.calories = calories;
        this.allergens = allergens;
        this.dietaryTags = dietaryTags;
    }
}
