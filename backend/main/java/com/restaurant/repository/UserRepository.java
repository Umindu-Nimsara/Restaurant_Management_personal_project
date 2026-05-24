package com.restaurant.repository;

import com.restaurant.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity
 * Provides CRUD operations and custom queries for user management
 * 
 * Spring Data MongoDB automatically implements these methods
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     * Find a user by email address
     * 
     * @param email the email to search for
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<User> findByEmail(String email);

    /**
     * Find a user by username
     * 
     * @param username the username to search for
     * @return Optional containing the user if found, empty otherwise
     */
    Optional<User> findByUsername(String username);

    /**
     * Find all users with a specific role
     * 
     * @param role the role to filter by (ADMIN, CHEF, WAITER)
     * @return List of users with the specified role
     */
    List<User> findByRole(String role);

    /**
     * Find all active users
     * 
     * @param isActive true for active users, false for inactive
     * @return List of users matching the active status
     */
    List<User> findByIsActive(Boolean isActive);

    /**
     * Find active users by role
     * 
     * @param role     the role to filter by
     * @param isActive true for active users, false for inactive
     * @return List of active users with the specified role
     */
    List<User> findByRoleAndIsActive(String role, Boolean isActive);

    /**
     * Check if a user exists with the given email
     * 
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Check if a user exists with the given username
     * 
     * @param username the username to check
     * @return true if user exists, false otherwise
     */
    boolean existsByUsername(String username);

    /**
     * Find user by email and active status
     * Useful for login validation
     * 
     * @param email    the user's email
     * @param isActive true for active users
     * @return Optional containing the user if found and active
     */
    Optional<User> findByEmailAndIsActive(String email, Boolean isActive);

    /**
     * Find user by username and active status
     * Useful for login validation
     * 
     * @param username the user's username
     * @param isActive true for active users
     * @return Optional containing the user if found and active
     */
    Optional<User> findByUsernameAndIsActive(String username, Boolean isActive);

    /**
     * Custom query to count users by role
     * Using @Query annotation for complex queries
     * 
     * @param role the role to count
     * @return number of users with the specified role
     */
    @Query(value = "{ 'role': ?0 }", count = true)
    long countByRole(String role);

    /**
     * Custom query to find users by role and active status
     * Example of using MongoDB JSON query syntax
     * 
     * @param role     the role to filter by
     * @param isActive active status
     * @return List of matching users
     */
    @Query("{ 'role': ?0, 'isActive': ?1 }")
    List<User> findActiveUsersByRole(String role, Boolean isActive);

    /**
     * Delete user by email
     * 
     * @param email the email of the user to delete
     */
    void deleteByEmail(String email);

    /**
     * Delete user by username
     * 
     * @param username the username of the user to delete
     */
    void deleteByUsername(String username);
}
