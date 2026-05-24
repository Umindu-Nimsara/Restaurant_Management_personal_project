package com.restaurant.controller;

import com.restaurant.dto.UserRegistrationDto;
import com.restaurant.dto.UserResponseDto;
import com.restaurant.model.Role;
import com.restaurant.model.User;
import com.restaurant.security.IsAdmin;
import com.restaurant.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * User Management Controller
 * 
 * Endpoints for managing users in the system.
 * Access Control:
 * - User Management: ADMIN ONLY
 * 
 * All endpoints in this controller require ADMIN role.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@IsAdmin // All endpoints require ADMIN role
public class UserController {

    private final UserService userService;
    private final ModelMapper modelMapper;

    /**
     * Get all users
     * 
     * Access: ADMIN only
     * 
     * @return list of all users
     */
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        log.info("Fetching all users");
        List<User> users = userService.getAllUsers();
        List<UserResponseDto> response = users.stream()
                .map(user -> modelMapper.map(user, UserResponseDto.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    /**
     * Get user by ID
     * 
     * Access: ADMIN only
     * 
     * @param id user ID
     * @return user details
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable String id) {
        log.info("Fetching user by ID: {}", id);
        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
        UserResponseDto response = modelMapper.map(user, UserResponseDto.class);
        return ResponseEntity.ok(response);
    }

    /**
     * Create new user
     * 
     * Access: ADMIN only
     * 
     * @param userDto user registration details
     * @return created user
     */
    @PostMapping
    public ResponseEntity<UserResponseDto> createUser(@Valid @RequestBody UserRegistrationDto userDto) {
        log.info("Creating new user: {}", userDto.getUsername());

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        user.setRole(userDto.getRole().name()); // Convert Role enum to String
        user.setIsActive(userDto.getIsActive());

        User createdUser = userService.createUser(user);
        UserResponseDto response = modelMapper.map(createdUser, UserResponseDto.class);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update user
     * 
     * Access: ADMIN only
     * 
     * @param id      user ID
     * @param userDto updated user details
     * @return updated user
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserRegistrationDto userDto) {
        log.info("Updating user: {}", id);

        User updates = new User();
        updates.setUsername(userDto.getUsername());
        updates.setEmail(userDto.getEmail());
        updates.setRole(userDto.getRole().name()); // Convert Role enum to String
        updates.setIsActive(userDto.getIsActive());

        User updatedUser = userService.updateUser(id, updates);
        UserResponseDto response = modelMapper.map(updatedUser, UserResponseDto.class);

        return ResponseEntity.ok(response);
    }

    /**
     * Deactivate user (soft delete)
     * 
     * Access: ADMIN only
     * 
     * @param id user ID
     * @return deactivated user
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<UserResponseDto> deactivateUser(@PathVariable String id) {
        log.info("Deactivating user: {}", id);
        User deactivatedUser = userService.deactivateUser(id);
        UserResponseDto response = modelMapper.map(deactivatedUser, UserResponseDto.class);
        return ResponseEntity.ok(response);
    }

    /**
     * Activate user
     * 
     * Access: ADMIN only
     * 
     * @param id user ID
     * @return activated user
     */
    @PatchMapping("/{id}/activate")
    public ResponseEntity<UserResponseDto> activateUser(@PathVariable String id) {
        log.info("Activating user: {}", id);
        User activatedUser = userService.activateUser(id);
        UserResponseDto response = modelMapper.map(activatedUser, UserResponseDto.class);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete user permanently
     * 
     * Access: ADMIN only
     * 
     * @param id user ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        log.info("Deleting user permanently: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get users by role
     * 
     * Access: ADMIN only
     * 
     * @param role user role (ADMIN, CHEF, WAITER)
     * @return list of users with specified role
     */
    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserResponseDto>> getUsersByRole(@PathVariable Role role) {
        log.info("Fetching users by role: {}", role);
        List<User> users = userService.getUsersByRole(role);
        List<UserResponseDto> response = users.stream()
                .map(user -> modelMapper.map(user, UserResponseDto.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    /**
     * Get active users
     * 
     * Access: ADMIN only
     * 
     * @return list of active users
     */
    @GetMapping("/active")
    public ResponseEntity<List<UserResponseDto>> getActiveUsers() {
        log.info("Fetching active users");
        List<User> users = userService.getActiveUsers();
        List<UserResponseDto> response = users.stream()
                .map(user -> modelMapper.map(user, UserResponseDto.class))
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }
}
