package com.restaurant.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Waitlist Entry Document
 *
 * Represents a customer waiting for a table when no immediate reservation
 * is available at their preferred date/time.
 *
 * Required fields (per spec):
 * customerName, phone, guestCount, addedAt, status
 *
 * Extended fields:
 * email, preferredDate, preferredTime, notes, notifiedAt
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reservation_waitlist")
public class WaitlistEntry {

    /** MongoDB ObjectId */
    @Id
    private String id;

    // ── Customer Info ─────────────────────────────────────────────────────────

    /** Full name of the waiting customer */
    @NotBlank(message = "Customer name is required")
    private String customerName;

    /** Contact phone number */
    @NotBlank(message = "Phone number is required")
    private String phone;

    /** Contact email (optional) */
    private String email;

    // ── Request Details ───────────────────────────────────────────────────────

    /** Number of guests in the party */
    @Min(value = 1, message = "Guest count must be at least 1")
    private int guestCount;

    /**
     * Customer's preferred date.
     * Null = "any available date soon".
     */
    @Indexed
    private LocalDate preferredDate;

    /**
     * Customer's preferred time slot.
     * Null = "any time on preferredDate".
     */
    private LocalTime preferredTime;

    /** Additional notes (dietary needs, accessibility, etc.) */
    private String notes;

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /** Current waitlist state */
    @Indexed
    private WaitlistStatus status = WaitlistStatus.WAITING;

    /**
     * Timestamp when the customer was added to the waitlist.
     * Used for fair first-come-first-served ordering.
     */
    @CreatedDate
    @Indexed
    private LocalDateTime addedAt;

    /**
     * Timestamp when staff notified the customer that a table is available.
     * Null until status transitions to NOTIFIED.
     */
    private LocalDateTime notifiedAt;

    /**
     * If the customer was seated, reference to the resulting Reservation ID.
     */
    private String convertedReservationId;

    /** Staff member who added this entry */
    private String addedBy;

    /** Last modification timestamp */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Mark as notified and stamp the time */
    public void markAsNotified() {
        this.status = WaitlistStatus.NOTIFIED;
        this.notifiedAt = LocalDateTime.now();
    }

    /** Mark as seated and link the resulting reservation */
    public void markAsSeated(String reservationId) {
        this.status = WaitlistStatus.SEATED;
        this.convertedReservationId = reservationId;
    }
}
