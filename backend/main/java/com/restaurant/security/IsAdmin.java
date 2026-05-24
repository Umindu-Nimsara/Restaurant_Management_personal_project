package com.restaurant.security;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for ADMIN role authorization
 * 
 * Use this annotation on controller methods or classes that should only be
 * accessible by users with ADMIN role.
 * 
 * Example:
 * 
 * <pre>
 * {@code
 * @IsAdmin
 * @DeleteMapping("/users/{id}")
 * public ResponseEntity<Void> deleteUser(@PathVariable String id) {
 *     // Only ADMIN can access this endpoint
 * }
 * }
 * </pre>
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('ADMIN')")
public @interface IsAdmin {
}
