package com.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * Login Request DTO
 * 
 * Contains credentials for user authentication.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {

    /**
     * Username or email
     */
    @NotBlank(message = "Username is required")
    private String username;

    /**
     * User password
     */
    @NotBlank(message = "Password is required")
    private String password;
}
