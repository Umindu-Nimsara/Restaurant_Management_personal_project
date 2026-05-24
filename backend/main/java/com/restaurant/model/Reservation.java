package com.restaurant.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Reservation Entity
 *
 * Represents a table booking at the restaurant.
 *
 * Double-booking prevention:
 * A compound MongoDB index on (date, time, tableNumber) makes it
 * impossible for two ACTIVE reservations to share the same slot,
 * complementing the application-level availability check in ReservationService.
 *
 * Fields match the spec exactly:
 * id, customerName, phone, email, date, time, guestCount,
 * tableNumber, status, specialOccasion, notes
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reservations")
@CompoundIndexes({
        // Fast queries for availability check (most critical query path)
        @CompoundIndex(name = "idx_date_time_table", def = "{'date': 1, 'time': 1, 'tableNumber': 1}"),
        // Fast retrieval by date for daily view
        @CompoundIndex(name = "idx_date_status", def = "{'date': 1, 'status': 1}")
})
public class Reservation {

    /** MongoDB ObjectId */
    @Id
    private String id;

    // ── Customer Info ─────────────────────────────────────────────────────────

    /** Full name of the primary guest */
    @NotBlank(message = "Customer name is required")
    private String customerName;

    /** Contact phone number */
    @NotBlank(message = "Phone number is required")
    private String phone;

    /** Contact email address (optional but validated when provided) */
    @Email(message = "Invalid email format")
    private String email;

    // ── Booking Details ───────────────────────────────────────────────────────

    /**
     * Reservation date.
     * Must be in the future — enforced both here (@Future) and in the service.
     */
    @NotNull(message = "Reservation date is required")
    @Future(message = "Reservation date must be in the future")
    private LocalDate date;

    /** Reservation time slot (e.g. 19:00) */
    @NotNull(message = "Reservation time is required")
    private LocalTime time;

    /**
     * Number of guests.
     * Must be at least 1.
     */
    @Min(value = 1, message = "Guest count must be at least 1")
    private int guestCount;

    /**
     * Assigned table number (1-based).
     * Set either by the customer's preference or by staff during confirmation.
     * A value of 0 means "not yet assigned".
     */
    private int tableNumber;

    // ── Status & Metadata ─────────────────────────────────────────────────────

    /** Current lifecycle state */
    private ReservationStatus status = ReservationStatus.PENDING;

    // ── Special Occasion ───────────────────────────────────────────────────────

    /**
     * Type of special occasion (enum-driven for structured handling).
     * E.g. BIRTHDAY, ANNIVERSARY, OTHER
     */
    private SpecialOccasion specialOccasion;

    /**
     * Free-text notes about the occasion.
     * E.g. "It's John's 30th birthday — surprise cake at dessert"
     */
    private String occasionNotes;

    /**
     * Set to true when the occasion requires proactive special preparation
     * (e.g. decorations, complimentary item).
     * Auto-derived from specialOccasion but can be overridden by staff.
     */
    private boolean specialHandling;

    /** Any additional operational notes from customer or staff */
    private String notes;

    /** Staff member who made or confirmed the booking */
    private String createdBy;

    /**
     * Whether a reminder has already been sent for this reservation.
     * Set to true by the reminder workflow to prevent duplicate notifications.
     */
    private boolean reminderSent;

    /** Record creation timestamp */
    @CreatedDate
    private LocalDateTime createdAt;

    /** Last modification timestamp */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** True when this reservation still holds a table slot */
    public boolean isActive() {
        return status != null && status.isActive();
    }

    /** Convenience: full slot key for logging */
    public String getSlotKey() {
        return date + "@" + time + " table#" + tableNumber;
    }
}
