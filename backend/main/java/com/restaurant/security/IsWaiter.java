package com.restaurant.security;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for WAITER role authorization
 * 
 * Use this annotation on controller methods or classes that should only be
 * accessible by users with WAITER role (includes ADMIN).
 * 
 * Example:
 * 
 * <pre>
 * {@code
 * @IsWaiter
 * @PostMapping("/orders")
 * public ResponseEntity<Order> createOrder(@RequestBody OrderDTO orderDTO) {
 *     // ADMIN and WAITER can access this endpoint
 * }
 * }
 * </pre>
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
public @interface IsWaiter {
}
