package com.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * UnauthorizedException
 *
 * Thrown when a user attempts an action they are not permitted to perform —
 * either because they are not authenticated, their token is invalid/expired,
 * or they lack the required role/permission.
 *
 * Maps to HTTP 403 Forbidden (business-level access denial).
 * Use HTTP 401 Unauthorized for token/authentication failures
 * via {@link org.springframework.security.access.AccessDeniedException} or
 * {@link org.springframework.security.core.AuthenticationException} instead.
 *
 * Usage examples:
 * 
 * <pre>
 * throw new UnauthorizedException("You do not have permission to delete orders");
 * throw new UnauthorizedException("Access denied: ADMIN role required");
 * </pre>
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class UnauthorizedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Construct with a descriptive message about the denied action.
     *
     * @param message description of the unauthorized access attempt
     */
    public UnauthorizedException(String message) {
        super(message);
    }

    /**
     * Construct with a message and an underlying cause.
     *
     * @param message description of the unauthorized access attempt
     * @param cause   the underlying exception
     */
    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
