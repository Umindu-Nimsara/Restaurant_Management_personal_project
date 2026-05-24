package com.restaurant.dto;

import com.restaurant.model.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Update Order Status Request DTO
 * 
 * DTO for updating order status.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderStatusRequest {

    /**
     * New status (required)
     */
    @NotNull(message = "Status is required")
    private OrderStatus status;

    /**
     * Username of person changing the status
     */
    private String changedBy;

    /**
     * Optional note about the status change
     */
    private String note;
}
