package com.restaurant.dto;

import com.restaurant.model.OrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Create Order Request DTO
 * 
 * DTO for creating a new order.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {

    /**
     * Table number (required)
     */
    @NotNull(message = "Table number is required")
    @Positive(message = "Table number must be positive")
    private Integer tableNumber;

    /**
     * Waiter username (required)
     */
    @NotNull(message = "Waiter username is required")
    private String waiterUsername;

    /**
     * List of order items (required, at least one)
     */
    @NotNull(message = "Order items are required")
    @NotEmpty(message = "Order must have at least one item")
    @Valid
    private List<OrderItem> items;

    /**
     * Customer name (optional)
     */
    private String customerName;

    /**
     * Additional notes (optional)
     */
    private String notes;
}
