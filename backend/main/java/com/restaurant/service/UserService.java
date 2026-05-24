package com.restaurant.service;

import com.restaurant.model.Role;
import com.restaurant.model.User;
import com.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for User management
 * Handles business logic for user operations including:
 * - User creation with BCrypt password hashing
 * - User retrieval and search
 * - User updates
 * - Password management
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Create a new user with hashed password
     * 
     * @param user the user to create
     * @return the created user with hashed password
     * @throws IllegalArgumentException if email or username already exists
     */
    @Transactional
    public User createUser(User user) {
        log.info("Creating new user with username: {}", user.getUsername());

        // Validate unique email
        if (userRepository.existsByEmail(user.getEmail())) {
            log.error("Email already exists: {}", user.getEmail());
            throw new IllegalArgumentException("Email already exists: " + user.getEmail());
        }

        // Validate unique username
        if (userRepository.existsByUsername(user.getUsername())) {
            log.error("Username already exists: {}", user.getUsername());
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }

        // Hash the password using BCrypt
        String hashedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        // Set default active status if not provided
        if (user.getIsActive() == null) {
            user.setIsActive(true);
        }

        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());

        return savedUser;
    }

    /**
     * Find user by ID
     * 
     * @param id the user ID
     * @return Optional containing the user if found
     */
    public Optional<User> getUserById(String id) {
        log.debug("Fetching user by ID: {}", id);
        return userRepository.findById(id);
    }

    /**
     * Find user by email
     * 
     * @param email the user's email
     * @return Optional containing the user if found
     */
    public Optional<User> getUserByEmail(String email) {
        log.debug("Fetching user by email: {}", email);
        return userRepository.findByEmail(email);
    }

    /**
     * Find user by username
     * 
     * @param username the user's username
     * @return Optional containing the user if found
     */
    public Optional<User> getUserByUsername(String username) {
        log.debug("Fetching user by username: {}", username);
        return userRepository.findByUsername(username);
    }

    /**
     * Get all users
     * 
     * @return List of all users
     */
    public List<User> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll();
    }

    /**
     * Get users by role
     * 
     * @param role the role to filter by (e.g. "ADMIN", "CHEF", "WAITER")
     * @return List of users with the specified role
     */
    public List<User> getUsersByRole(Role role) {
        log.debug("Fetching users by role: {}", role);
        return userRepository.findByRole(role.name());
    }

    /**
     * Get active users
     * 
     * @return List of active users
     */
    public List<User> getActiveUsers() {
        log.debug("Fetching active users");
        return userRepository.findByIsActive(true);
    }

    /**
     * Get inactive users
     * 
     * @return List of inactive users
     */
    public List<User> getInactiveUsers() {
        log.debug("Fetching inactive users");
        return userRepository.findByIsActive(false);
    }

    /**
     * Get active users by role
     * 
     * @param role the role to filter by (e.g. "ADMIN", "CHEF", "WAITER")
     * @return List of active users with the specified role
     */
    public List<User> getActiveUsersByRole(String role) {
        log.debug("Fetching active users by role: {}", role);
        return userRepository.findByRoleAndIsActive(role, true);
    }

    /**
     * Update user information
     * Password is not updated through this method
     * 
     * @param id          the user ID
     * @param updatedUser the updated user information
     * @return the updated user
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public User updateUser(String id, User updatedUser) {
        log.info("Updating user with ID: {}", id);

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        // Update fields (except password and ID)
        if (updatedUser.getUsername() != null && !updatedUser.getUsername().equals(existingUser.getUsername())) {
            if (userRepository.existsByUsername(updatedUser.getUsername())) {
                throw new IllegalArgumentException("Username already exists: " + updatedUser.getUsername());
            }
            existingUser.setUsername(updatedUser.getUsername());
        }

        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(existingUser.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new IllegalArgumentException("Email already exists: " + updatedUser.getEmail());
            }
            existingUser.setEmail(updatedUser.getEmail());
        }

        if (updatedUser.getRole() != null) {
            existingUser.setRole(updatedUser.getRole());
        }

        if (updatedUser.getIsActive() != null) {
            existingUser.setIsActive(updatedUser.getIsActive());
        }

        User savedUser = userRepository.save(existingUser);
        log.info("User updated successfully: {}", savedUser.getId());

        return savedUser;
    }

    /**
     * Update user password
     * 
     * @param id          the user ID
     * @param newPassword the new password (will be hashed)
     * @return the updated user
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public User updatePassword(String id, String newPassword) {
        log.info("Updating password for user ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        // Hash the new password
        String hashedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(hashedPassword);

        User savedUser = userRepository.save(user);
        log.info("Password updated successfully for user: {}", savedUser.getUsername());

        return savedUser;
    }

    /**
     * Verify user password
     * 
     * @param rawPassword     the raw password to verify
     * @param encodedPassword the encoded password from database
     * @return true if password matches, false otherwise
     */
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * Deactivate user (soft delete)
     * 
     * @param id the user ID
     * @return the deactivated user
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public User deactivateUser(String id) {
        log.info("Deactivating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        user.setIsActive(false);

        User savedUser = userRepository.save(user);
        log.info("User deactivated successfully: {}", savedUser.getUsername());

        return savedUser;
    }

    /**
     * Activate user
     * 
     * @param id the user ID
     * @return the activated user
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public User activateUser(String id) {
        log.info("Activating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + id));

        user.setIsActive(true);

        User savedUser = userRepository.save(user);
        log.info("User activated successfully: {}", savedUser.getUsername());

        return savedUser;
    }

    /**
     * Delete user (hard delete)
     * 
     * @param id the user ID
     * @throws IllegalArgumentException if user not found
     */
    @Transactional
    public void deleteUser(String id) {
        log.info("Deleting user with ID: {}", id);

        if (!userRepository.existsById(id)) {
            throw new IllegalArgumentException("User not found with ID: " + id);
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully with ID: {}", id);
    }

    /**
     * Count users by role
     * 
     * @param role the role to count (e.g. "ADMIN", "CHEF", "WAITER")
     * @return number of users with the specified role
     */
    public long countUsersByRole(String role) {
        log.debug("Counting users by role: {}", role);
        return userRepository.countByRole(role);
    }

    /**
     * Check if email exists
     * 
     * @param email the email to check
     * @return true if exists, false otherwise
     */
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Check if username exists
     * 
     * @param username the username to check
     * @return true if exists, false otherwise
     */
    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }
}
