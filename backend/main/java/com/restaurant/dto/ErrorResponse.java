package com.restaurant.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * ErrorResponse DTO
 *
 * Standardised error payload returned by
 * {@link com.restaurant.exception.GlobalExceptionHandler}
 * for every error condition across the entire API.
 *
 * Example JSON (validation error):
 * 
 * <pre>
 * {
 *   "timestamp": "2026-02-26T15:49:46",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Validation failed for 1 field(s)",
 *   "path": "/api/orders",
 *   "validationErrors": {
 *     "quantity": "must be greater than 0",
 *     "tableNumber": "must not be null"
 *   }
 * }
 * </pre>
 *
 * Example JSON (not-found error):
 * 
 * <pre>
 * {
 *   "timestamp": "2026-02-26T15:49:46",
 *   "status": 404,
 *   "error": "Not Found",
 *   "message": "Order not found with id: 'abc123'",
 *   "path": "/api/orders/abc123"
 * }
 * </pre>
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Omit null fields (e.g. validationErrors when absent)
public class ErrorResponse {

    /**
     * When the error occurred (ISO-8601, no timezone — always server local time).
     */
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private final LocalDateTime timestamp;

    /**
     * HTTP status code, e.g. 400, 401, 403, 404, 409, 500.
     */
    private final int status;

    /**
     * Short HTTP reason phrase, e.g. "Bad Request", "Not Found".
     */
    private final String error;

    /**
     * Human-readable description of what went wrong.
     */
    private final String message;

    /**
     * The request URI that triggered the error (e.g. "/api/orders/abc123").
     */
    private final String path;

    /**
     * Per-field validation errors produced by {@code @Valid}.
     * Present only when the error is a {@code MethodArgumentNotValidException}
     * or {@code ConstraintViolationException}.
     * Key = field name, Value = violation message.
     */
    private final Map<String, String> validationErrors;
}
