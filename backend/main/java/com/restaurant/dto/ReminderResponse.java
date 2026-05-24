package com.restaurant.dto;

import com.restaurant.model.SpecialOccasion;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Reminder Response DTO
 *
 * Returned by GET /api/reservations/reminders?date=YYYY-MM-DD
 *
 * Contains all fields needed to contact the customer and brief the staff,
 * without exposing the full Reservation document.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
public class ReminderResponse {

    private String reservationId;

    // ── Customer contact info ─────────────────────────────────────────────────
    private String customerName;
    private String phone;
    private String email;

    // ── Booking summary ───────────────────────────────────────────────────────
    private LocalDate date;
    private LocalTime time;
    private int guestCount;
    private int tableNumber;
    private String status;

    // ── Special occasion context (for staff briefing) ─────────────────────────
    private SpecialOccasion specialOccasion;
    private String occasionNotes;
    private boolean specialHandling;
    private String staffNote; // derived from SpecialOccasion.getStaffNote()

    // ── Reminder tracking ─────────────────────────────────────────────────────
    private boolean reminderSent;

    // ── Constructors ──────────────────────────────────────────────────────────

    public ReminderResponse() {
    }

    public ReminderResponse(String reservationId, String customerName, String phone,
            String email, LocalDate date, LocalTime time,
            int guestCount, int tableNumber, String status,
            SpecialOccasion specialOccasion, String occasionNotes,
            boolean specialHandling, boolean reminderSent) {
        this.reservationId = reservationId;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
        this.date = date;
        this.time = time;
        this.guestCount = guestCount;
        this.tableNumber = tableNumber;
        this.status = status;
        this.specialOccasion = specialOccasion;
        this.occasionNotes = occasionNotes;
        this.specialHandling = specialHandling;
        this.reminderSent = reminderSent;
        this.staffNote = specialOccasion != null ? specialOccasion.getStaffNote() : null;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String v) {
        this.reservationId = v;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String v) {
        this.customerName = v;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String v) {
        this.phone = v;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String v) {
        this.email = v;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate v) {
        this.date = v;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime v) {
        this.time = v;
    }

    public int getGuestCount() {
        return guestCount;
    }

    public void setGuestCount(int v) {
        this.guestCount = v;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int v) {
        this.tableNumber = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public SpecialOccasion getSpecialOccasion() {
        return specialOccasion;
    }

    public void setSpecialOccasion(SpecialOccasion v) {
        this.specialOccasion = v;
    }

    public String getOccasionNotes() {
        return occasionNotes;
    }

    public void setOccasionNotes(String v) {
        this.occasionNotes = v;
    }

    public boolean isSpecialHandling() {
        return specialHandling;
    }

    public void setSpecialHandling(boolean v) {
        this.specialHandling = v;
    }

    public String getStaffNote() {
        return staffNote;
    }

    public void setStaffNote(String v) {
        this.staffNote = v;
    }

    public boolean isReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(boolean v) {
        this.reminderSent = v;
    }
}
