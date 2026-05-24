package com.restaurant.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * ResourceNotFoundException
 *
 * Thrown when a requested resource cannot be found in the database.
 *
 * Maps to HTTP 404 Not Found.
 *
 * Usage examples:
 * 
 * <pre>
 * throw new ResourceNotFoundException("Order", "id", orderId);
 * throw new ResourceNotFoundException("Menu item with name '" + name + "' not found");
 * </pre>
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** The type of resource that was not found (e.g. "Order", "MenuItem") */
    private final String resourceName;

    /** The field used to look up the resource (e.g. "id", "name") */
    private final String fieldName;

    /** The value of the field that was searched (e.g. "abc123") */
    private final Object fieldValue;

    /**
     * Construct with resource name, field name, and field value.
     * Produces a message like: "Order not found with id: 'abc123'"
     *
     * @param resourceName name of the entity type
     * @param fieldName    name of the lookup field
     * @param fieldValue   value that was searched
     */
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
        this.resourceName = resourceName;
        this.fieldName = fieldName;
        this.fieldValue = fieldValue;
    }

    /**
     * Construct with a custom message.
     * Use when a simple formatted message is not sufficient.
     *
     * @param message descriptive error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
        this.resourceName = null;
        this.fieldName = null;
        this.fieldValue = null;
    }

    /**
     * Construct with a custom message and a root cause.
     *
     * @param message descriptive error message
     * @param cause   the underlying exception
     */
    public ResourceNotFoundException(String message, Throwable cause) {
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
