package com.restaurant.security;

import com.restaurant.model.User;
import com.restaurant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom UserDetailsService implementation for Spring Security
 * 
 * This service is used by Spring Security to authenticate users.
 * It loads user data from MongoDB and converts it to Spring Security's
 * UserDetails format.
 * 
 * Features:
 * - Loads user by username (used during login)
 * - Converts Role enum to GrantedAuthority
 * - Checks if user account is active
 * - Provides authorities for role-based access control
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Load user by username for Spring Security authentication
     * 
     * This method is called during the authentication process.
     * The username can be either the actual username or email.
     * 
     * @param username the username or email to search for
     * @return UserDetails object containing user information and authorities
     * @throws UsernameNotFoundException if user is not found or inactive
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user by username: {}", username);

        // Try to find user by username first, then by email
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() -> {
                    log.error("User not found with username or email: {}", username);
                    return new UsernameNotFoundException("User not found with username or email: " + username);
                });

        // Check if user account is active
        if (!user.getIsActive()) {
            log.error("User account is inactive: {}", username);
            throw new UsernameNotFoundException("User account is inactive: " + username);
        }

        log.info("User loaded successfully: {} with role: {}", user.getUsername(), user.getRole());

        // Convert to Spring Security UserDetails
        return buildUserDetails(user);
    }

    /**
     * Build Spring Security UserDetails from our User entity
     * 
     * @param user the user entity from database
     * @return UserDetails object for Spring Security
     */
    private UserDetails buildUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword()) // BCrypt hashed password
                .authorities(getAuthorities(user))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.getIsActive())
                .build();
    }

    /**
     * Convert user role to Spring Security authorities
     * 
     * Spring Security requires roles to be prefixed with "ROLE_"
     * Example: Role.ADMIN becomes "ROLE_ADMIN"
     * 
     * @param user the user entity
     * @return collection of granted authorities
     */
    private Collection<? extends GrantedAuthority> getAuthorities(User user) {
        // Spring Security requires "ROLE_" prefix
        String roleName = "ROLE_" + user.getRole();
        log.debug("Granting authority: {}", roleName);

        return Collections.singletonList(new SimpleGrantedAuthority(roleName));
    }

    /**
     * Load user details by email (alternative method)
     * Useful for email-based login
     * 
     * @param email the user's email
     * @return UserDetails object
     * @throws UsernameNotFoundException if user not found
     */
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);

        User user = userRepository.findByEmailAndIsActive(email, true)
                .orElseThrow(() -> {
                    log.error("Active user not found with email: {}", email);
                    return new UsernameNotFoundException("Active user not found with email: " + email);
                });

        log.info("User loaded successfully by email: {} with role: {}", user.getEmail(), user.getRole());

        return buildUserDetails(user);
    }

    /**
     * Check if username exists and is active
     * 
     * @param username the username to check
     * @return true if exists and active, false otherwise
     */
    public boolean isUserActive(String username) {
        return userRepository.findByUsernameAndIsActive(username, true).isPresent();
    }
}
