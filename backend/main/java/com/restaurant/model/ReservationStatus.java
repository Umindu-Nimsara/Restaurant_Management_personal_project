package com.restaurant.model;

import java.util.Set;

/**
 * Reservation Status Enum
 *
 * Models the full lifecycle of a table reservation:
 *
 * PENDING ──► CONFIRMED ──► ARRIVED ──► COMPLETED
 * │ │ ▲
 * └──────► CANCELLED NO_SHOW ───┘ (terminal)
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
public enum ReservationStatus {

    /** Booking received but not yet acknowledged */
    PENDING,

    /** Booking acknowledged and table held */
    CONFIRMED,

    /** Customer has arrived at the restaurant */
    ARRIVED,

    /** Dining session finished, table released */
    COMPLETED,

    /** Customer did not turn up and did not cancel */
    NO_SHOW,

    /** Reservation was cancelled (by customer or staff) */
    CANCELLED;

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Terminal states — no further transitions allowed */
    private static final Set<ReservationStatus> TERMINAL = Set.of(COMPLETED, NO_SHOW, CANCELLED);

    /** Returns true if the reservation is still active (holds a table) */
    public boolean isActive() {
        return this == PENDING || this == CONFIRMED || this == ARRIVED;
    }

    /** Returns true if no further status changes are possible */
    public boolean isTerminal() {
        return TERMINAL.contains(this);
    }

    /**
     * Guard method — throws if the transition is not allowed.
     * Keep business rules here rather than scattered in services.
     */
    public void assertCanTransitionTo(ReservationStatus next) {
        if (isTerminal()) {
            throw new IllegalStateException(
                    "Cannot transition from terminal status: " + this);
        }
        // ARRIVED can only go to COMPLETED or NO_SHOW
        if (this == ARRIVED && (next == PENDING || next == CONFIRMED)) {
            throw new IllegalStateException(
                    "Cannot move backwards from ARRIVED to " + next);
        }
    }

    public String getDisplayName() {
        return switch (this) {
            case PENDING -> "Pending";
            case CONFIRMED -> "Confirmed";
            case ARRIVED -> "Arrived";
            case COMPLETED -> "Completed";
            case NO_SHOW -> "No-Show";
            case CANCELLED -> "Cancelled";
        };
    }
}
