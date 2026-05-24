package com.restaurant.service;

import com.restaurant.dto.AvailabilityResponse;
import com.restaurant.dto.ReminderResponse;
import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import com.restaurant.model.WaitlistEntry;
import com.restaurant.model.WaitlistStatus;
import com.restaurant.repository.ReservationRepository;
import com.restaurant.repository.WaitlistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Reservation Service
 *
 * Core business logic for table reservation management.
 *
 * ── Table configuration
 * ───────────────────────────────────────────────────────
 * The restaurant's table layout is modelled as a simple constant map here.
 * In a production system, this would live in a "tables" collection so managers
 * can change table counts and capacities without code deployments.
 *
 * Table # │ Capacity
 * ─────────┼─────────
 * 1–4 │ 2 (couples / small groups)
 * 5–8 │ 4 (family / small group)
 * 9–10 │ 6 (larger groups)
 * 11–12 │ 10 (private dining / parties)
 *
 * Total: 12 tables
 *
 * ── Double-booking prevention
 * ─────────────────────────────────────────────────
 * We block a ±1-hour window around a reservation time. For example, a booking
 * at 19:00 occupies table in [18:00, 20:00]. This prevents consecutive bookings
 * with no turnaround time. The window is configurable via SLOT_WINDOW_HOURS.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final WaitlistRepository waitlistRepository;

    // ── Restaurant table configuration ────────────────────────────────────────

    /** Statuses that "hold" a table slot */
    private static final List<ReservationStatus> ACTIVE_STATUSES = List.of(ReservationStatus.PENDING,
            ReservationStatus.CONFIRMED,
            ReservationStatus.ARRIVED);

    /**
     * How many hours before/after a booking to block the table (turnaround time)
     */
    private static final long SLOT_WINDOW_HOURS = 1L;

    /**
     * Table map: tableNumber → capacity.
     * Immutable — represents the physical layout of the restaurant.
     */
    private static final java.util.Map<Integer, Integer> TABLE_CAPACITIES = java.util.Map.ofEntries(
            java.util.Map.entry(1, 2),
            java.util.Map.entry(2, 2),
            java.util.Map.entry(3, 2),
            java.util.Map.entry(4, 2),
            java.util.Map.entry(5, 4),
            java.util.Map.entry(6, 4),
            java.util.Map.entry(7, 4),
            java.util.Map.entry(8, 4),
            java.util.Map.entry(9, 6),
            java.util.Map.entry(10, 6),
            java.util.Map.entry(11, 10),
            java.util.Map.entry(12, 10));

    // =========================================================================
    // CREATE
    // =========================================================================

    /**
     * Create a new reservation after passing all validation gates.
     *
     * Validation order:
     * 1. Date must be today or in the future
     * 2. Guest count ≥ 1 (also enforced by @Min on the model)
     * 3. If tableNumber is specified (> 0):
     * a. Table must exist in the layout
     * b. Table capacity must accommodate guestCount
     * c. Table must be available in the time window (no conflicting booking)
     * 4. If tableNumber == 0 (auto-assign):
     * a. Find the smallest available table that fits the party
     *
     * @param reservation Incoming reservation payload
     * @param createdBy   Username of the staff member creating the booking
     * @return Persisted reservation
     */
    @Transactional
    public Reservation createReservation(Reservation reservation, String createdBy) {
        log.info("Creating reservation for {} on {} at {}",
                reservation.getCustomerName(), reservation.getDate(), reservation.getTime());

        // 1. Date validation
        validateFutureDate(reservation.getDate());

        // 2. Guest count
        if (reservation.getGuestCount() < 1) {
            throw new IllegalArgumentException("Guest count must be at least 1");
        }

        // 3/4. Table assignment & availability
        if (reservation.getTableNumber() > 0) {
            // Explicit table requested
            validateTableExists(reservation.getTableNumber());
            validateTableCapacity(reservation.getTableNumber(), reservation.getGuestCount());
            assertTableAvailable(reservation.getDate(),
                    reservation.getTime(),
                    reservation.getTableNumber(),
                    null /* not an update */);
        } else {
            // Auto-assign: pick the smallest fitting available table
            int assigned = autoAssignTable(reservation.getDate(),
                    reservation.getTime(),
                    reservation.getGuestCount());
            reservation.setTableNumber(assigned);
        }

        // Special occasion: auto-set specialHandling flag
        if (reservation.getSpecialOccasion() != null) {
            reservation.setSpecialHandling(
                    reservation.getSpecialOccasion().requiresSpecialHandling());
        }

        // Defaults
        if (reservation.getStatus() == null) {
            reservation.setStatus(ReservationStatus.PENDING);
        }
        reservation.setCreatedBy(createdBy);

        Reservation saved = reservationRepository.save(reservation);
        log.info("Reservation created: id={} slot={}", saved.getId(), saved.getSlotKey());
        return saved;
    }

    // =========================================================================
    // READ
    // =========================================================================

    /**
     * Retrieve all reservations (admin/operational view).
     */
    public List<Reservation> getAllReservations() {
        log.info("Fetching all reservations");
        return reservationRepository.findAll();
    }

    /**
     * Retrieve a reservation by ID.
     */
    public Reservation getReservationById(String id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found: " + id));
    }

    /**
     * Retrieve reservations for a specific date, ordered by time.
     */
    public List<Reservation> getReservationsByDate(LocalDate date) {
        log.info("Fetching reservations for {}", date);
        return reservationRepository.findByDateOrderByTimeAsc(date);
    }

    /**
     * Retrieve all upcoming active reservations (from today).
     */
    public List<Reservation> getUpcomingReservations() {
        log.info("Fetching upcoming reservations");
        return reservationRepository.findUpcomingReservations(LocalDate.now(), ACTIVE_STATUSES);
    }

    // =========================================================================
    // AVAILABILITY CHECK
    // =========================================================================

    /**
     * Check which tables are available for the requested date, time and party size.
     *
     * Algorithm:
     * 1. Find all active reservations whose time overlaps the ±SLOT_WINDOW window
     * 2. Collect occupied table numbers
     * 3. Build a list of tables NOT in the occupied set whose capacity ≥ guestCount
     * 4. Return the full AvailabilityResponse (available tables + booked tables)
     *
     * GET /api/reservations/availability?date=2026-02-14&time=19:00&guests=4
     *
     * @param date       Requested date
     * @param time       Requested time
     * @param guestCount Minimum party size (0 = show all available tables)
     * @return Availability response with table details
     */
    public AvailabilityResponse checkAvailability(LocalDate date, LocalTime time, int guestCount) {
        log.info("Checking availability: {} {} guests={}", date, time, guestCount);

        LocalTime windowStart = time.minusHours(SLOT_WINDOW_HOURS);
        LocalTime windowEnd = time.plusHours(SLOT_WINDOW_HOURS);

        // Which tables are already booked in this window?
        List<Reservation> occupied = reservationRepository
                .findOccupiedTablesInWindow(date, windowStart, windowEnd, ACTIVE_STATUSES);

        Set<Integer> bookedNumbers = occupied.stream()
                .map(Reservation::getTableNumber)
                .collect(Collectors.toSet());

        // Build available-table list
        int minCapacity = Math.max(guestCount, 1);
        List<AvailabilityResponse.TableSlot> available = new ArrayList<>();

        for (var entry : TABLE_CAPACITIES.entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .toList()) {

            int tableNum = entry.getKey();
            int capacity = entry.getValue();

            if (!bookedNumbers.contains(tableNum) && capacity >= minCapacity) {
                available.add(new AvailabilityResponse.TableSlot(
                        tableNum,
                        capacity,
                        capacity >= guestCount));
            }
        }

        List<Integer> bookedList = new ArrayList<>(bookedNumbers);
        java.util.Collections.sort(bookedList);

        return new AvailabilityResponse(
                date, time, guestCount,
                TABLE_CAPACITIES.size(),
                available,
                bookedList);
    }

    // =========================================================================
    // STATUS UPDATE
    // =========================================================================

    /**
     * Update the reservation's lifecycle status.
     *
     * PATCH /api/reservations/{id}/status?status=CONFIRMED
     *
     * Enforces valid transitions via ReservationStatus.assertCanTransitionTo().
     *
     * @param id     Reservation ID
     * @param status New status
     * @return Updated reservation
     */
    @Transactional
    public Reservation updateStatus(String id, ReservationStatus status) {
        log.info("Updating reservation {} status → {}", id, status);

        Reservation reservation = getReservationById(id);
        reservation.getStatus().assertCanTransitionTo(status);

        reservation.setStatus(status);
        Reservation updated = reservationRepository.save(reservation);
        log.info("Reservation {} status updated to {}", id, status);
        return updated;
    }

    // =========================================================================
    // WAITLIST MANAGEMENT
    // =========================================================================

    /**
     * Add a customer to the waitlist.
     *
     * POST /api/reservations/waitlist
     *
     * Prevents adding a duplicate active entry for the same phone + preferredDate.
     *
     * @param entry   Waitlist entry payload
     * @param addedBy Username of staff adding the entry
     * @return Persisted WaitlistEntry
     */
    @Transactional
    public WaitlistEntry addToWaitlist(WaitlistEntry entry, String addedBy) {
        log.info("Adding {} to waitlist (guests={})", entry.getCustomerName(), entry.getGuestCount());

        if (entry.getGuestCount() < 1) {
            throw new IllegalArgumentException("Guest count must be at least 1");
        }

        // Prevent duplicate active entries for same phone on same date
        List<WaitlistStatus> activeStatuses = List.of(WaitlistStatus.WAITING, WaitlistStatus.NOTIFIED);
        List<WaitlistEntry> existing = waitlistRepository.findActiveEntriesByPhone(entry.getPhone(), activeStatuses);

        boolean duplicate = existing.stream().anyMatch(e -> entry.getPreferredDate() != null &&
                entry.getPreferredDate().equals(e.getPreferredDate()));

        if (duplicate) {
            throw new IllegalStateException(
                    "An active waitlist entry already exists for " + entry.getPhone() +
                            " on " + entry.getPreferredDate());
        }

        entry.setStatus(WaitlistStatus.WAITING);
        entry.setAddedBy(addedBy);

        WaitlistEntry saved = waitlistRepository.save(entry);
        log.info("Waitlist entry created: id={}", saved.getId());
        return saved;
    }

    /**
     * Get the current waitlist.
     *
     * GET /api/reservations/waitlist[?date=YYYY-MM-DD&activeOnly=true]
     *
     * @param date       Optional: filter by preferredDate
     * @param activeOnly If true, only return WAITING / NOTIFIED entries
     * @return Filtered waitlist entries ordered by addedAt (FIFO)
     */
    public List<WaitlistEntry> getWaitlist(LocalDate date, boolean activeOnly) {
        log.info("Fetching waitlist date={} activeOnly={}", date, activeOnly);

        if (date != null && activeOnly) {
            return waitlistRepository.findActiveEntriesForDate(
                    date, List.of(WaitlistStatus.WAITING, WaitlistStatus.NOTIFIED));
        }
        if (date != null) {
            return waitlistRepository.findByPreferredDateOrderByAddedAtAsc(date);
        }
        if (activeOnly) {
            return waitlistRepository.findByStatusInOrderByAddedAtAsc(
                    List.of(WaitlistStatus.WAITING, WaitlistStatus.NOTIFIED));
        }
        return waitlistRepository.findAll();
    }

    /**
     * Mark a waitlist entry as NOTIFIED (staff called the customer).
     *
     * PATCH /api/reservations/waitlist/{id}/notify
     */
    @Transactional
    public WaitlistEntry notifyWaitlistEntry(String id) {
        WaitlistEntry entry = waitlistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Waitlist entry not found: " + id));

        if (entry.getStatus().isTerminal()) {
            throw new IllegalStateException(
                    "Cannot notify — entry is already " + entry.getStatus().getDisplayName());
        }
        entry.markAsNotified();
        return waitlistRepository.save(entry);
    }

    /**
     * Convert a waitlist entry to a confirmed reservation ("seat" the customer).
     * Creates the reservation and updates the waitlist entry atomically.
     *
     * PATCH /api/reservations/waitlist/{id}/seat
     */
    @Transactional
    public Reservation seatWaitlistEntry(String waitlistId, Reservation reservationPayload,
            String createdBy) {

        WaitlistEntry entry = waitlistRepository.findById(waitlistId)
                .orElseThrow(() -> new RuntimeException("Waitlist entry not found: " + waitlistId));

        if (entry.getStatus().isTerminal()) {
            throw new IllegalStateException(
                    "Cannot seat — entry status is " + entry.getStatus().getDisplayName());
        }

        // Fill in customer details from the waitlist entry
        reservationPayload.setCustomerName(entry.getCustomerName());
        reservationPayload.setPhone(entry.getPhone());
        if (entry.getEmail() != null)
            reservationPayload.setEmail(entry.getEmail());
        if (reservationPayload.getGuestCount() < 1) {
            reservationPayload.setGuestCount(entry.getGuestCount());
        }

        Reservation created = createReservation(reservationPayload, createdBy);
        entry.markAsSeated(created.getId());
        waitlistRepository.save(entry);

        log.info("Waitlist entry {} converted to reservation {}", waitlistId, created.getId());
        return created;
    }

    // =========================================================================
    // REMINDER MANAGEMENT
    // =========================================================================

    /**
     * Get all reservations on a target date that need reminder calls.
     *
     * "Needs reminder" = status is PENDING or CONFIRMED and reminderSent == false.
     *
     * Intended use: staff runs this each morning for tomorrow's bookings.
     *
     * GET /api/reservations/reminders?date=2026-02-14
     *
     * @param date Target date (defaults to tomorrow if null)
     * @return List of ReminderResponse DTOs with full customer contact info
     */
    public List<ReminderResponse> getReminders(LocalDate date) {
        LocalDate targetDate = (date != null) ? date : LocalDate.now().plusDays(1);
        log.info("Getting reminders for {}", targetDate);

        List<ReservationStatus> contactableStatuses = List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

        List<Reservation> reservations = reservationRepository
                .findReservationsNeedingReminder(targetDate, contactableStatuses);

        return reservations.stream()
                .map(r -> new ReminderResponse(
                        r.getId(),
                        r.getCustomerName(),
                        r.getPhone(),
                        r.getEmail(),
                        r.getDate(),
                        r.getTime(),
                        r.getGuestCount(),
                        r.getTableNumber(),
                        r.getStatus() != null ? r.getStatus().getDisplayName() : null,
                        r.getSpecialOccasion(),
                        r.getOccasionNotes(),
                        r.isSpecialHandling(),
                        r.isReminderSent()))
                .collect(Collectors.toList());
    }

    /**
     * Mark a reservation as having had its reminder sent.
     * Prevents the same booking appearing in subsequent reminder calls.
     *
     * PATCH /api/reservations/{id}/reminder-sent
     *
     * @param id Reservation ID
     * @return Updated reservation
     */
    @Transactional
    public Reservation markReminderSent(String id) {
        log.info("Marking reminder sent for reservation {}", id);
        Reservation reservation = getReservationById(id);
        reservation.setReminderSent(true);
        return reservationRepository.save(reservation);
    }

    // =========================================================================
    // CANCEL / DELETE
    // =========================================================================

    /**
     * Cancel a reservation (soft — status set to CANCELLED, record kept).
     *
     * DELETE /api/reservations/{id}
     *
     * @param id Reservation ID
     * @return Cancelled reservation
     */
    @Transactional
    public Reservation cancelReservation(String id) {
        log.info("Cancelling reservation: {}", id);

        Reservation reservation = getReservationById(id);

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Reservation is already cancelled");
        }
        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        Reservation cancelled = reservationRepository.save(reservation);
        log.info("Reservation {} cancelled (slot freed: {})", id, cancelled.getSlotKey());
        return cancelled;
    }

    // =========================================================================
    // PRIVATE HELPERS
    // =========================================================================

    /**
     * Validate that the reservation date is not in the past.
     * "Today" is allowed — useful for same-day walk-in bookings.
     */
    private void validateFutureDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Reservation date is required");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Reservation date must be today or in the future, got: " + date);
        }
    }

    /** Throw if the requested table number is not in the restaurant layout. */
    private void validateTableExists(int tableNumber) {
        if (!TABLE_CAPACITIES.containsKey(tableNumber)) {
            throw new IllegalArgumentException(
                    "Table " + tableNumber + " does not exist. " +
                            "Valid range: 1–" + TABLE_CAPACITIES.size());
        }
    }

    /** Throw if the table cannot accommodate the requested guest count. */
    private void validateTableCapacity(int tableNumber, int guestCount) {
        int capacity = TABLE_CAPACITIES.get(tableNumber);
        if (guestCount > capacity) {
            throw new IllegalArgumentException(
                    "Table " + tableNumber + " has capacity " + capacity +
                            " but " + guestCount + " guests were requested");
        }
    }

    /**
     * Throw if the table already has an ACTIVE booking within ±SLOT_WINDOW_HOURS.
     *
     * @param excludeId When updating an existing reservation, pass its own ID
     *                  so it's excluded from the conflict check.
     */
    private void assertTableAvailable(LocalDate date, LocalTime time,
            int tableNumber, String excludeId) {

        LocalTime windowStart = time.minusHours(SLOT_WINDOW_HOURS);
        LocalTime windowEnd = time.plusHours(SLOT_WINDOW_HOURS);

        List<Reservation> conflicts = reservationRepository
                .findConflictingReservations(date, windowStart, windowEnd,
                        tableNumber, ACTIVE_STATUSES);

        // Exclude the reservation being updated
        if (excludeId != null) {
            conflicts = conflicts.stream()
                    .filter(r -> !r.getId().equals(excludeId))
                    .toList();
        }

        if (!conflicts.isEmpty()) {
            Reservation clash = conflicts.get(0);
            throw new IllegalStateException(
                    "Table " + tableNumber + " is already reserved on " + date +
                            " at " + clash.getTime() + " (conflicts with window " +
                            windowStart + "–" + windowEnd + ")");
        }
    }

    /**
     * Find the lowest-numbered table that:
     * (a) has capacity ≥ guestCount, AND
     * (b) has no conflicting active reservation in the time window.
     *
     * @throws IllegalStateException if the restaurant is fully booked for the slot
     */
    private int autoAssignTable(LocalDate date, LocalTime time, int guestCount) {
        LocalTime windowStart = time.minusHours(SLOT_WINDOW_HOURS);
        LocalTime windowEnd = time.plusHours(SLOT_WINDOW_HOURS);

        List<Reservation> occupied = reservationRepository
                .findOccupiedTablesInWindow(date, windowStart, windowEnd, ACTIVE_STATUSES);

        Set<Integer> bookedNumbers = occupied.stream()
                .map(Reservation::getTableNumber)
                .collect(Collectors.toSet());

        return TABLE_CAPACITIES.entrySet().stream()
                .filter(e -> e.getValue() >= guestCount)
                .filter(e -> !bookedNumbers.contains(e.getKey()))
                .map(java.util.Map.Entry::getKey)
                .min(Integer::compareTo)
                .orElseThrow(() -> new IllegalStateException(
                        "No available tables for " + guestCount + " guests on " +
                                date + " at " + time));
    }
}
