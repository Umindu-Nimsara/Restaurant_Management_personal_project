package com.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Authentication Response DTO
 * 
 * Contains JWT token and user details after successful authentication.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    /**
     * JWT access token
     */
    private String token;

    /**
     * Token type (always "Bearer")
     */
    @Builder.Default
    private String type = "Bearer";

    /**
     * User ID
     */
    private String id;

    /**
     * Username
     */
    private String username;

    /**
     * User email
     */
    private String email;

    /**
     * User's full name
     */
    private String fullName;

    /**
     * User role
     */
    private String role;

    /**
     * Success message
     */
    private String message;

    /**
     * Token expiration time in milliseconds
     */
    private Long expiresIn;
}
