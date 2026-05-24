package com.restaurant.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Availability Response DTO
 *
 * Returned by GET /api/reservations/availability
 *
 * Contains:
 * - the queried date/time slot
 * - total tables configured in the restaurant
 * - list of available table numbers with their capacities
 * - list of already-booked table numbers
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
public class AvailabilityResponse {

    private LocalDate date;
    private LocalTime time;
    private int requestedGuestCount;
    private int totalTables;
    private boolean available;
    private List<TableSlot> availableTables;
    private List<Integer> bookedTableNumbers;

    // ── Constructor ───────────────────────────────────────────────────────────

    public AvailabilityResponse() {
    }

    public AvailabilityResponse(LocalDate date, LocalTime time, int requestedGuestCount,
            int totalTables, List<TableSlot> availableTables,
            List<Integer> bookedTableNumbers) {
        this.date = date;
        this.time = time;
        this.requestedGuestCount = requestedGuestCount;
        this.totalTables = totalTables;
        this.availableTables = availableTables;
        this.bookedTableNumbers = bookedTableNumbers;
        this.available = !availableTables.isEmpty();
    }

    // ── Inner record: one available table slot ────────────────────────────────

    /**
     * Represents a single table that is free at the requested slot.
     */
    public record TableSlot(int tableNumber, int capacity, boolean suitableForGroup) {
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public int getRequestedGuestCount() {
        return requestedGuestCount;
    }

    public void setRequestedGuestCount(int requestedGuestCount) {
        this.requestedGuestCount = requestedGuestCount;
    }

    public int getTotalTables() {
        return totalTables;
    }

    public void setTotalTables(int totalTables) {
        this.totalTables = totalTables;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public List<TableSlot> getAvailableTables() {
        return availableTables;
    }

    public void setAvailableTables(List<TableSlot> availableTables) {
        this.availableTables = availableTables;
        this.available = availableTables != null && !availableTables.isEmpty();
    }

    public List<Integer> getBookedTableNumbers() {
        return bookedTableNumbers;
    }

    public void setBookedTableNumbers(List<Integer> bookedTableNumbers) {
        this.bookedTableNumbers = bookedTableNumbers;
    }
}
