package com.restaurant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for Password Update
 * 
 * Used when a user wants to change their password
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordUpdateDto {

    /**
     * Current password (for verification)
     */
    @NotBlank(message = "Current password is required")
    private String currentPassword;

    /**
     * New password
     */
    @NotBlank(message = "New password is required")
    @Size(min = 6, max = 100, message = "New password must be at least 6 characters")
    private String newPassword;

    /**
     * Confirm new password
     */
    @NotBlank(message = "Password confirmation is required")
    private String confirmPassword;
}
