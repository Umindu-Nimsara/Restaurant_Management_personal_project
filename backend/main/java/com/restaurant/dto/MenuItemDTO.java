package com.restaurant.dto;

import com.restaurant.model.MenuCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Menu Item DTO (Data Transfer Object)
 * 
 * Container class for menu item DTOs.
 * Contains nested classes for different data transfer scenarios.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
public class MenuItemDTO {

    /**
     * Menu Item Request DTO
     * Used when creating or updating a menu item
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
        private String name;

        @NotNull(message = "Category is required")
        private MenuCategory category;

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than 0")
        @DecimalMax(value = "999999.99", message = "Price must be less than 1,000,000")
        private BigDecimal price;

        @Size(max = 500, message = "Description must not exceed 500 characters")
        private String description;

        @Pattern(regexp = "^(https?://.*|)$", message = "Image URL must be a valid HTTP/HTTPS URL or empty")
        private String imageUrl;

        private Boolean isAvailable = true;

        @Size(max = 50, message = "Portion size must not exceed 50 characters")
        private String portionSize;
    }

    /**
     * Menu Item Response DTO
     * Used when returning menu item data to the client
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {

        private String id;
        private String name;
        private MenuCategory category;
        private String categoryDisplayName;
        private BigDecimal price;
        private String description;
        private String imageUrl;
        private Boolean isAvailable;
        private String portionSize;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        /**
         * Constructor that includes category display name
         */
        public Response(String id, String name, MenuCategory category, BigDecimal price,
                String description, String imageUrl, Boolean isAvailable,
                String portionSize, LocalDateTime createdAt, LocalDateTime updatedAt) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.categoryDisplayName = category != null ? category.getDisplayName() : null;
            this.price = price;
            this.description = description;
            this.imageUrl = imageUrl;
            this.isAvailable = isAvailable;
            this.portionSize = portionSize;
            this.createdAt = createdAt;
            this.updatedAt = updatedAt;
        }
    }

    /**
     * Menu Item Summary DTO
     * Used for listing menu items (minimal data)
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Summary {

        private String id;
        private String name;
        private MenuCategory category;
        private BigDecimal price;
        private Boolean isAvailable;
        private String imageUrl;
    }

    /**
     * Availability Toggle DTO
     * Used when toggling availability status
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailabilityUpdate {

        @NotNull(message = "Availability status is required")
        private Boolean isAvailable;
    }
}
