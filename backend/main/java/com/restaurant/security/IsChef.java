package com.restaurant.security;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for CHEF role authorization
 * 
 * Use this annotation on controller methods or classes that should only be
 * accessible by users with CHEF role (includes ADMIN).
 * 
 * Example:
 * 
 * <pre>
 * {@code
 * @IsChef
 * @GetMapping("/inventory")
 * public ResponseEntity<List<InventoryItem>> getInventory() {
 *     // ADMIN and CHEF can access this endpoint
 * }
 * }
 * </pre>
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasAnyRole('ADMIN', 'CHEF')")
public @interface IsChef {
}
