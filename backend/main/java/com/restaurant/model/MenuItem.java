package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MenuItem Entity
 * 
 * Represents a menu item in the restaurant's menu.
 * Stored in MongoDB collection "menu_items".
 * 
 * Features:
 * - Full CRUD operations
 * - Availability status tracking
 * - Automatic timestamp management
 * - Validation for all fields
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "menu_items")
public class MenuItem {

    /**
     * Unique identifier for the menu item
     */
    @Id
    private String id;

    /**
     * Name of the menu item
     * Required, 3-100 characters
     */
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
    @Indexed
    private String name;

    /**
     * Category of the menu item
     * Required, must be one of: STARTERS, MAIN_COURSE, BEVERAGES, DESSERTS
     */
    @NotNull(message = "Category is required")
    private MenuCategory category;

    /**
     * Price of the menu item
     * Required, must be positive
     */
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    @DecimalMax(value = "999999.99", message = "Price must be less than 1,000,000")
    private BigDecimal price;

    /**
     * Description of the menu item
     * Optional, max 500 characters
     */
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    /**
     * URL of the menu item image
     * Optional, valid URL format
     */
    @Pattern(regexp = "^(https?://.*|)$", message = "Image URL must be a valid HTTP/HTTPS URL or empty")
    private String imageUrl;

    /**
     * Availability status of the menu item
     * Default: true
     */
    @NotNull(message = "Availability status is required")
    private Boolean isAvailable = true;

    /**
     * Portion size of the menu item
     * Example: "250g", "500ml", "1 piece", "Medium", "Large"
     */
    @Size(max = 50, message = "Portion size must not exceed 50 characters")
    private String portionSize;

    /**
     * Timestamp when the menu item was created
     * Automatically set by MongoDB
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Timestamp when the menu item was last updated
     * Automatically updated by MongoDB
     */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Nutrition information for the menu item
     * Embedded document containing calories, allergens, dietary tags
     */
    private NutritionInfo nutritionInfo;

    /**
     * Price history tracking
     * List of all price changes with timestamps
     */
    private java.util.List<PriceHistory> priceHistory = new java.util.ArrayList<>();

    /**
     * Constructor for creating a new menu item with essential fields
     * 
     * @param name        Name of the item
     * @param category    Category of the item
     * @param price       Price of the item
     * @param description Description of the item
     */
    public MenuItem(String name, MenuCategory category, BigDecimal price, String description) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.description = description;
        this.isAvailable = true;
    }

    /**
     * Toggle the availability status of the menu item
     */
    public void toggleAvailability() {
        this.isAvailable = !this.isAvailable;
    }

    /**
     * Check if the menu item is available
     * 
     * @return true if available, false otherwise
     */
    public boolean isAvailable() {
        return this.isAvailable != null && this.isAvailable;
    }

    /**
     * Add price change to history and update current price
     * 
     * @param newPrice  New price to set
     * @param changedBy Username of person making the change
     * @param reason    Optional reason for price change
     */
    public void addPriceChange(BigDecimal newPrice, String changedBy, String reason) {
        if (this.price != null && !this.price.equals(newPrice)) {
            PriceHistory historyEntry = new PriceHistory();
            historyEntry.setOldPrice(this.price);
            historyEntry.setNewPrice(newPrice);
            historyEntry.setChangedAt(LocalDateTime.now());
            historyEntry.setChangedBy(changedBy);
            historyEntry.setReason(reason);

            if (this.priceHistory == null) {
                this.priceHistory = new java.util.ArrayList<>();
            }
            this.priceHistory.add(historyEntry);
        }
        this.price = newPrice;
    }
}
