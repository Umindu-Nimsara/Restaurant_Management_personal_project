package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ComboMeal Entity
 * 
 * Represents a combination meal (set meal) consisting of multiple menu items
 * offered at a discounted price.
 * 
 * Features:
 * - Contains multiple menu items
 * - Discounted combo price
 * - Automatic savings calculation
 * - Availability status
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "combo_meals")
public class ComboMeal {

    /**
     * Unique identifier for the combo meal
     */
    @Id
    private String id;

    /**
     * Name of the combo meal
     * Example: "Lunch Special", "Family Feast", "Birthday Combo"
     */
    @NotBlank(message = "Combo name is required")
    @Size(min = 3, max = 100, message = "Combo name must be between 3 and 100 characters")
    private String name;

    /**
     * Description of the combo meal
     */
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    /**
     * List of menu item IDs included in this combo
     * DBRef maintains reference to MenuItem documents
     */
    @NotEmpty(message = "Combo must contain at least one menu item")
    @DBRef
    private List<MenuItem> menuItems = new ArrayList<>();

    /**
     * Combo price (discounted price for the set)
     * Should be less than sum of individual item prices
     */
    @NotNull(message = "Combo price is required")
    @DecimalMin(value = "0.01", message = "Combo price must be greater than 0")
    @DecimalMax(value = "999999.99", message = "Combo price must be less than 1,000,000")
    private BigDecimal comboPrice;

    /**
     * Image URL for the combo meal
     */
    @Pattern(regexp = "^(https?://.*|)$", message = "Image URL must be a valid HTTP/HTTPS URL or empty")
    private String imageUrl;

    /**
     * Availability status of the combo
     * Combo is available only if all items are available
     */
    @NotNull(message = "Availability status is required")
    private Boolean isAvailable = true;

    /**
     * Category of the combo (optional grouping)
     */
    private String comboCategory;

    /**
     * Validity period start
     */
    private LocalDateTime validFrom;

    /**
     * Validity period end
     */
    private LocalDateTime validUntil;

    /**
     * Timestamp when the combo was created
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Timestamp when the combo was last updated
     */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Calculate total price if items were purchased individually
     * 
     * @return Sum of individual menu item prices
     */
    public BigDecimal getIndividualTotal() {
        if (menuItems == null || menuItems.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return menuItems.stream()
                .map(MenuItem::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculate savings amount
     * 
     * @return Difference between individual total and combo price
     */
    public BigDecimal getSavings() {
        if (comboPrice == null) {
            return BigDecimal.ZERO;
        }
        return getIndividualTotal().subtract(comboPrice);
    }

    /**
     * Calculate savings percentage
     * 
     * @return Percentage saved
     */
    public Double getSavingsPercentage() {
        BigDecimal individualTotal = getIndividualTotal();
        if (individualTotal.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return getSavings()
                .divide(individualTotal, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .doubleValue();
    }

    /**
     * Check if all menu items in combo are available
     * 
     * @return true if all items are available
     */
    public boolean areAllItemsAvailable() {
        if (menuItems == null || menuItems.isEmpty()) {
            return false;
        }
        return menuItems.stream()
                .allMatch(item -> item.getIsAvailable() != null && item.getIsAvailable());
    }

    /**
     * Check if combo is currently valid based on validity period
     * 
     * @return true if within validity period
     */
    public boolean isCurrentlyValid() {
        LocalDateTime now = LocalDateTime.now();

        if (validFrom != null && now.isBefore(validFrom)) {
            return false;
        }

        if (validUntil != null && now.isAfter(validUntil)) {
            return false;
        }

        return true;
    }

    /**
     * Check if combo is available for ordering
     * Considers availability flag, item availability, and validity period
     * 
     * @return true if combo can be ordered
     */
    public boolean isAvailableForOrder() {
        return isAvailable != null && isAvailable
                && areAllItemsAvailable()
                && isCurrentlyValid();
    }

    /**
     * Get count of items in combo
     * 
     * @return Number of menu items
     */
    public int getItemCount() {
        return menuItems != null ? menuItems.size() : 0;
    }

    /**
     * Toggle availability status
     */
    public void toggleAvailability() {
        this.isAvailable = !this.isAvailable;
    }
}
