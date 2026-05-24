package com.restaurant.repository;

import com.restaurant.model.Reservation;
import com.restaurant.model.ReservationStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Reservation Repository
 *
 * Key availability-check query:
 * findConflictingReservations(date, timeFrom, timeTo, tableNumber)
 *
 * A "conflicting" booking is one that is ACTIVE (PENDING / CONFIRMED / ARRIVED)
 * on the same date, overlaps the requested time window, and occupies the same
 * table. With a 2-hour slot window this covers the typical dinner service.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface ReservationRepository extends MongoRepository<Reservation, String> {

        // ── Availability Checks ───────────────────────────────────────────────────

        /**
         * Find ACTIVE reservations on a given date for a specific table
         * whose time falls within [windowStart, windowEnd].
         *
         * Used to detect double-booking before creating/updating a reservation.
         *
         * @param date           Reservation date
         * @param windowStart    Start of the blocked window (e.g. requestedTime - 1h)
         * @param windowEnd      End of the blocked window (e.g. requestedTime + 1h)
         * @param tableNumber    Table number to check
         * @param activeStatuses List of statuses considered "active"
         * @return Conflicting reservations
         */
        @Query("{ 'date': ?0, 'time': { $gte: ?1, $lte: ?2 }, 'tableNumber': ?3, 'status': { $in: ?4 } }")
        List<Reservation> findConflictingReservations(LocalDate date,
                        LocalTime windowStart,
                        LocalTime windowEnd,
                        int tableNumber,
                        List<ReservationStatus> activeStatuses);

        /**
         * Find ALL active reservations on a date at a specific time window.
         * Used by the availability endpoint to see which tables are occupied.
         *
         * @param date           Date to query
         * @param windowStart    Window start time
         * @param windowEnd      Window end time
         * @param activeStatuses Active status list
         * @return Reservations occupying tables in the window
         */
        @Query("{ 'date': ?0, 'time': { $gte: ?1, $lte: ?2 }, 'status': { $in: ?3 } }")
        List<Reservation> findOccupiedTablesInWindow(LocalDate date,
                        LocalTime windowStart,
                        LocalTime windowEnd,
                        List<ReservationStatus> activeStatuses);

        // ── Listing Queries ───────────────────────────────────────────────────────

        /** All reservations for a specific date, ordered by time. */
        List<Reservation> findByDateOrderByTimeAsc(LocalDate date);

        /** All reservations for a date with a specific status. */
        List<Reservation> findByDateAndStatus(LocalDate date, ReservationStatus status);

        /** All reservations for a date range. */
        @Query("{ 'date': { $gte: ?0, $lte: ?1 } }")
        List<Reservation> findByDateBetweenOrderByDateAscTimeAsc(LocalDate startDate,
                        LocalDate endDate);

        /** Reservations for a specific customer (phone lookup). */
        List<Reservation> findByPhone(String phone);

        /** Count of active reservations for a date (used in statistics). */
        long countByDateAndStatusIn(LocalDate date, List<ReservationStatus> statuses);

        /** All reservations with a given status. */
        List<Reservation> findByStatus(ReservationStatus status);

        /** All upcoming active reservations from today onwards. */
        @Query("{ 'date': { $gte: ?0 }, 'status': { $in: ?1 } }")
        List<Reservation> findUpcomingReservations(LocalDate fromDate,
                        List<ReservationStatus> activeStatuses);

        // ── Reminder Queries ──────────────────────────────────────────────────────

        /**
         * Find reservations on a specific date that:
         * (a) are CONFIRMED or PENDING (active / contactable),
         * (b) have NOT yet had a reminder sent.
         *
         * Used by GET /api/reservations/reminders?date=YYYY-MM-DD
         * to produce the daily call-list for front-of-house staff.
         *
         * @param date     The date whose reservations need reminders
         * @param statuses Active statuses to include
         * @return Reservations needing a reminder call/message
         */
        @Query("{ 'date': ?0, 'reminderSent': false, 'status': { $in: ?1 } }")
        List<Reservation> findReservationsNeedingReminder(LocalDate date,
                        List<ReservationStatus> statuses);

        /**
         * Find reservations by special occasion type.
         * Used to generate special-handling briefing lists.
         */
        @Query("{ 'specialOccasion': ?0, 'date': { $gte: ?1 }, 'status': { $in: ?2 } }")
        List<Reservation> findUpcomingBySpecialOccasion(String specialOccasion,
                        LocalDate fromDate,
                        List<ReservationStatus> activeStatuses);
}
