package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * User entity for Restaurant Management System
 * Represents users with different roles: ADMIN, CHEF, WAITER
 * 
 * Features:
 * - Unique email and username
 * - BCrypt hashed password
 * - Role-based access control
 * - Automatic timestamp management
 * - Active/Inactive status
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {

    /**
     * Unique identifier for the user (MongoDB ObjectId)
     */
    @Id
    private String id;

    /**
     * Username for login (must be unique)
     */
    @Indexed(unique = true)
    private String username;

    /**
     * Email address (must be unique)
     */
    @Indexed(unique = true)
    private String email;

    /**
     * BCrypt hashed password
     * Never store plain text passwords!
     */
    private String password;

    /**
     * User's full name
     */
    private String fullName;

    /**
     * User's role in the system
     * Options: ADMIN, CHEF, WAITER, USER
     */
    private String role;

    /**
     * Timestamp when the user account was created
     * Automatically populated by MongoDB auditing
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Timestamp when the user account was last updated
     * Automatically updated by MongoDB auditing
     */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Flag to indicate if the user account is active
     * Inactive users cannot log in
     * Default: true
     */
    private Boolean isActive = true;

    /**
     * Constructor without id, createdAt, and updatedAt
     * Used when creating new users (MongoDB will generate these)
     */
    public User(String username, String email, String password, String fullName, String role, Boolean isActive) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = isActive;
    }

    /**
     * Constructor without id, createdAt, updatedAt, and isActive
     * isActive defaults to true
     */
    public User(String username, String email, String password, String fullName, String role) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.isActive = true;
    }
}
