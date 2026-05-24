package com.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * DuplicateResourceException
 *
 * Thrown when an attempt is made to create a resource that already exists
 * (e.g. registering a username or email that is already taken).
 *
 * Maps to HTTP 409 Conflict.
 *
 * Usage examples:
 * 
 * <pre>
 * throw new DuplicateResourceException("User", "username", username);
 * throw new DuplicateResourceException("A menu item with this name already exists");
 * </pre>
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateResourceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** The type of resource that already exists */
    private final String resourceName;

    /** The field that caused the conflict */
    private final String fieldName;

    /** The conflicting field value */
    private final Object fieldValue;

    /**
     * Construct with resource name, field name, and conflicting value.
     * Produces a message like: "User already exists with username: 'john'"
     *
     * @param resourceName name of the entity type
     * @param fieldName    name of the conflicting field
     * @param fieldValue   the conflicting value
     */
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Construct with a custom message.
     *
     * @param message descriptive conflict message
     */
    public DuplicateResourceException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }

    /**
     * Construct with a custom message and a root cause.
     *
     * @param message descriptive conflict message
     * @param cause   the underlying exception
     */
    public DuplicateResourceException(String message, Throwable cause) {
        super(message, cause);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }

    public String getResourceName() {
        return resourceName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public Object getFieldValue() {
        return fieldValue;
    }
}
