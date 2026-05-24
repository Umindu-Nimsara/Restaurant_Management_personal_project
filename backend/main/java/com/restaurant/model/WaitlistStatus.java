package com.restaurant.model;

/**
 * Waitlist Entry Status Enum
 *
 * Lifecycle of a waitlist entry:
 *
 * WAITING ──► NOTIFIED ──► SEATED
 * │ │
 * └────────────┴──► EXPIRED | CANCELLED
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum WaitlistStatus {

    /** Customer is waiting for a table to become available */
    WAITING,

    /** Staff has contacted the customer — a table may be available soon */
    NOTIFIED,

    /** Customer has been seated (converted from waitlist to reservation) */
    SEATED,

    /** Waitlist entry expired (customer left or no longer relevant) */
    EXPIRED,

    /** Customer cancelled their waitlist request */
    CANCELLED;

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Returns true if the entry is still open and actionable */
    public boolean isActive() {
        return this == WAITING || this == NOTIFIED;
    }

    /** Returns true if the entry has reached a terminal state */
    public boolean isTerminal() {
        return this == SEATED || this == EXPIRED || this == CANCELLED;
    }

    public String getDisplayName() {
        return switch (this) {
            case WAITING -> "Waiting";
            case NOTIFIED -> "Notified";
            case SEATED -> "Seated";
            case EXPIRED -> "Expired";
            case CANCELLED -> "Cancelled";
        };
    }
}
