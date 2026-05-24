package com.restaurant.controller;

import com.restaurant.dto.AvailabilityResponse;
import com.restaurant.dto.ReminderResponse;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.WaitlistEntry;
import com.restaurant.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Table Reservation Controller
 *
 * REST API for the full table-reservation lifecycle.
 *
 * Endpoints (all under /api/reservations):
 *
 * POST / – Create reservation (ADMIN, WAITER)
 * GET / – List all reservations (ADMIN, WAITER)
 * GET /{id} – Get one by ID (ADMIN, WAITER)
 * GET /date/{date} – List for a date (ADMIN, WAITER)
 * GET /upcoming – Upcoming active bookings (ADMIN, WAITER)
 * GET /availability – Check table availability (ADMIN, WAITER)
 * PATCH /{id}/status – Update status (ADMIN, WAITER)
 * DELETE /{id} – Cancel (soft-delete) (ADMIN only)
 *
 * Access control uses Spring Security @PreAuthorize and the project's
 * existing @IsAdmin / @IsWaiter meta-annotations.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReservationController {

    private final ReservationService reservationService;

    // =========================================================================
    // POST /api/reservations — Create reservation
    // =========================================================================

    /**
     * Create a new table reservation.
     *
     * If {@code tableNumber} is 0 or omitted in the request body, the service
     * will auto-assign the smallest available table that fits the party.
     *
     * Validation (Bean Validation + service-layer guards):
     * - customerName, phone required
     * - date must be today or future
     * - guestCount ≥ 1
     * - table capacity must fit guestCount (if explicit tableNumber given)
     * - no conflicting active booking in ±1h window
     *
     * @param reservation Reservation payload
     * @param auth        Spring Security principal (to record who made the booking)
     * @return 201 Created with the persisted reservation
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> createReservation(
            @Valid @RequestBody Reservation reservation,
            Authentication auth) {

        try {
            String createdBy = auth != null ? auth.getName() : "system";
            Reservation created = reservationService.createReservation(reservation, createdBy);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservation created successfully");
            response.put("data", created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            log.warn("Reservation validation failed: {}", e.getMessage());
            return badRequest(e.getMessage());
        } catch (IllegalStateException e) {
            log.warn("Reservation conflict: {}", e.getMessage());
            return conflict(e.getMessage());
        } catch (Exception e) {
            log.error("Error creating reservation", e);
            return serverError(e);
        }
    }

    // =========================================================================
    // GET /api/reservations — List all
    // =========================================================================

    /**
     * List all reservations (admin / operational overview).
     *
     * Optional query params:
     * ?date=2026-02-14 – filter by specific date
     * ?upcoming=true – only future active bookings
     *
     * @param date     Optional date filter (ISO: yyyy-MM-dd)
     * @param upcoming If true, return only upcoming active bookings
     * @return List of reservations
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getAllReservations(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "false") boolean upcoming) {

        try {
            List<Reservation> reservations;

            if (upcoming) {
                reservations = reservationService.getUpcomingReservations();
            } else if (date != null) {
                reservations = reservationService.getReservationsByDate(date);
            } else {
                reservations = reservationService.getAllReservations();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservations retrieved successfully");
            response.put("data", reservations);
            response.put("count", reservations.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching reservations", e);
            return serverError(e);
        }
    }

    // =========================================================================
    // GET /api/reservations/{id} — Get one
    // =========================================================================

    /**
     * Retrieve a single reservation by its MongoDB ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getReservationById(@PathVariable String id) {
        try {
            Reservation reservation = reservationService.getReservationById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservation retrieved successfully");
            response.put("data", reservation);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.warn("Reservation not found: {}", id);
            return notFound(e.getMessage());
        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // GET /api/reservations/date/{date} — List by date
    // =========================================================================

    /**
     * List all reservations for a specific day, ordered by time.
     * Useful for the daily briefing view.
     *
     * @param date ISO date (e.g. 2026-02-14)
     */
    @GetMapping("/date/{date}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        try {
            List<Reservation> reservations = reservationService.getReservationsByDate(date);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservations for " + date + " retrieved");
            response.put("data", reservations);
            response.put("count", reservations.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // GET /api/reservations/upcoming — Upcoming bookings
    // =========================================================================

    /**
     * List all upcoming active reservations from today onwards.
     */
    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getUpcoming() {
        try {
            List<Reservation> reservations = reservationService.getUpcomingReservations();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Upcoming reservations retrieved");
            response.put("data", reservations);
            response.put("count", reservations.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // GET /api/reservations/availability — Check availability
    // =========================================================================

    /**
     * Check table availability for a given date, time, and optional party size.
     *
     * Returns:
     * - available: true/false
     * - availableTables: list of free tables with their capacities
     * - bookedTableNumbers: already-occupied tables in the window
     *
     * Query parameters:
     * date (required) ISO date: 2026-02-14
     * time (required) ISO time: 19:00
     * guests (optional) int ≥ 1, defaults to 1
     *
     * Example:
     * GET /api/reservations/availability?date=2026-02-14&time=19:00&guests=4
     */
    @GetMapping("/availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> checkAvailability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam(required = false, defaultValue = "1") int guests) {

        try {
            if (guests < 1) {
                return badRequest("Guest count must be at least 1");
            }

            AvailabilityResponse availability = reservationService.checkAvailability(date, time, guests);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", availability.isAvailable()
                    ? "Tables are available for your requested slot"
                    : "No available tables for the requested slot and party size");
            response.put("data", availability);
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("Error checking availability", e);
            return serverError(e);
        }
    }

    // =========================================================================
    // PATCH /api/reservations/{id}/status — Update status
    // =========================================================================

    /**
     * Update a reservation's lifecycle status.
     *
     * Valid transitions (enforced in ReservationStatus.assertCanTransitionTo):
     * PENDING → CONFIRMED | CANCELLED | NO_SHOW
     * CONFIRMED → ARRIVED | CANCELLED | NO_SHOW
     * ARRIVED → COMPLETED | NO_SHOW
     * (terminal statuses cannot be changed)
     *
     * @param id     Reservation ID
     * @param status New status value
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable String id,
            @RequestParam ReservationStatus status) {

        try {
            Reservation updated = reservationService.updateStatus(id, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Status updated to " + status.getDisplayName());
            response.put("data", updated);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.warn("Status update failed for {}: {}", id, e.getMessage());
            return badRequest(e.getMessage());
        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // DELETE /api/reservations/{id} — Cancel (soft-delete)
    // =========================================================================

    /**
     * Cancel a reservation.
     *
     * This is a soft-delete — the record is kept with status CANCELLED so the
     * history is preserved for auditing. The occupied table slot is freed
     * immediately upon cancellation.
     *
     * Only ADMIN can cancel a reservation (waiters should escalate to manager).
     *
     * @param id Reservation ID
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> cancelReservation(@PathVariable String id) {
        try {
            Reservation cancelled = reservationService.cancelReservation(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reservation cancelled successfully");
            response.put("data", cancelled);
            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            log.warn("Cancel failed for {}: {}", id, e.getMessage());
            return badRequest(e.getMessage());
        } catch (RuntimeException e) {
            log.warn("Reservation not found for cancel: {}", id);
            return notFound(e.getMessage());
        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // REMINDER MANAGEMENT
    // =========================================================================

    /**
     * Get the reminder call-list for a specific date.
     *
     * Returns reservations that:
     * - Are on the given date (defaults to tomorrow if not supplied)
     * - Have status PENDING or CONFIRMED
     * - Have NOT yet had a reminder sent (reminderSent == false)
     *
     * GET /api/reservations/reminders?date=2026-02-14
     *
     * @param date Target date (optional, defaults to tomorrow)
     */
    @GetMapping("/reminders")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getReminders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        try {
            List<ReminderResponse> reminders = reservationService.getReminders(date);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", reminders.isEmpty()
                    ? "No pending reminders for " + (date != null ? date : "tomorrow")
                    : reminders.size() + " reminder(s) pending");
            response.put("data", reminders);
            response.put("count", reminders.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching reminders", e);
            return serverError(e);
        }
    }

    /**
     * Mark a reservation as having had its reminder sent.
     * Call this after a successful phone/SMS reminder to prevent re-sending.
     *
     * PATCH /api/reservations/{id}/reminder-sent
     */
    @PatchMapping("/{id}/reminder-sent")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> markReminderSent(@PathVariable String id) {
        try {
            Reservation updated = reservationService.markReminderSent(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Reminder marked as sent");
            response.put("data", updated);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return notFound(e.getMessage());
        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // WAITLIST MANAGEMENT
    // =========================================================================

    /**
     * Add a customer to the waitlist.
     *
     * POST /api/reservations/waitlist
     * Body: { customerName, phone, guestCount, preferredDate?, preferredTime? }
     *
     * Rejects duplicate active entries for the same phone + preferredDate.
     */
    @PostMapping("/waitlist")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> addToWaitlist(
            @Valid @RequestBody WaitlistEntry entry,
            Authentication auth) {

        try {
            String addedBy = auth != null ? auth.getName() : "system";
            WaitlistEntry saved = reservationService.addToWaitlist(entry, addedBy);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Added to waitlist successfully");
            response.put("data", saved);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (IllegalStateException e) {
            return conflict(e.getMessage());
        } catch (Exception e) {
            log.error("Error adding to waitlist", e);
            return serverError(e);
        }
    }

    /**
     * Get the waitlist.
     *
     * GET /api/reservations/waitlist[?date=2026-02-14&activeOnly=true]
     *
     * Query params:
     * date – filter by preferredDate (optional)
     * activeOnly – if true, only return WAITING / NOTIFIED entries (default: false)
     */
    @GetMapping("/waitlist")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getWaitlist(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {

        try {
            List<WaitlistEntry> waitlist = reservationService.getWaitlist(date, activeOnly);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Waitlist retrieved successfully");
            response.put("data", waitlist);
            response.put("count", waitlist.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching waitlist", e);
            return serverError(e);
        }
    }

    /**
     * Mark a waitlist entry as NOTIFIED.
     * Call when a staff member has contacted the customer about a table opening.
     *
     * PATCH /api/reservations/waitlist/{id}/notify
     */
    @PatchMapping("/waitlist/{id}/notify")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> notifyWaitlistEntry(@PathVariable String id) {
        try {
            WaitlistEntry updated = reservationService.notifyWaitlistEntry(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Waitlist entry marked as NOTIFIED");
            response.put("data", updated);
            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            return badRequest(e.getMessage());
        } catch (RuntimeException e) {
            return notFound(e.getMessage());
        } catch (Exception e) {
            return serverError(e);
        }
    }

    /**
     * Convert a waitlist entry into a reservation (seat the customer).
     * Fills customer details from the waitlist entry automatically.
     *
     * PATCH /api/reservations/waitlist/{id}/seat
     * Body: { date, time, tableNumber? } — minimal reservation payload
     */
    @PatchMapping("/waitlist/{id}/seat")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAITER')")
    public ResponseEntity<Map<String, Object>> seatWaitlistEntry(
            @PathVariable String id,
            @RequestBody Reservation reservationPayload,
            Authentication auth) {

        try {
            String createdBy = auth != null ? auth.getName() : "system";
            Reservation created = reservationService.seatWaitlistEntry(id, reservationPayload, createdBy);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Waitlist customer seated — reservation created");
            response.put("data", created);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException e) {
            return badRequest(e.getMessage());
        } catch (IllegalStateException e) {
            return conflict(e.getMessage());
        } catch (RuntimeException e) {
            return notFound(e.getMessage());
        } catch (Exception e) {
            return serverError(e);
        }
    }

    // =========================================================================
    // Private helpers
    // =========================================================================

    private ResponseEntity<Map<String, Object>> badRequest(String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("error", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    private ResponseEntity<Map<String, Object>> conflict(String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("error", message);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    private ResponseEntity<Map<String, Object>> notFound(String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("error", message);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    private ResponseEntity<Map<String, Object>> serverError(Exception e) {
        log.error("Internal server error", e);
        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
