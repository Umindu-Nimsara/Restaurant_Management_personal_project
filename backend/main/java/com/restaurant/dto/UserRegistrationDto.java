package com.restaurant.dto;

import com.restaurant.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for User Registration
 * 
 * Used when creating a new user to ensure validation
 * and to separate API contract from internal entity structure
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationDto {

    /**
     * Username (must be unique and between 3-50 characters)
     */
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    /**
     * Email address (must be valid and unique)
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /**
     * Password (minimum 6 characters for security)
     */
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    /**
     * User role (ADMIN, CHEF, WAITER)
     */
    @NotNull(message = "Role is required")
    private Role role;

    /**
     * Active status (defaults to true)
     */
    private Boolean isActive = true;
}
