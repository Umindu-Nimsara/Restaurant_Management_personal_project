import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

// ─── Auth Header ──────────────────────────────────────────────────────────────
const getAuthHeader = () => {
    const token = localStorage.getItem('token');
    return {
        headers: {
            Authorization: `Bearer ${token}`,
            'Content-Type': 'application/json',
        },
    };
};

// ─── RESERVATION CRUD ─────────────────────────────────────────────────────────

/** Create a new reservation */
export const createReservation = async (data) => {
    try {
        const response = await axios.post(`${API_URL}/reservations`, data, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Get all reservations — optionally filter by ?date or ?upcoming=true */
export const getAllReservations = async ({ date, upcoming } = {}) => {
    try {
        const params = new URLSearchParams();
        if (date) params.append('date', date);
        if (upcoming) params.append('upcoming', 'true');
        const response = await axios.get(
            `${API_URL}/reservations?${params.toString()}`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Get a single reservation by ID */
export const getReservationById = async (id) => {
    try {
        const response = await axios.get(`${API_URL}/reservations/${id}`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Get reservations for a specific date */
export const getReservationsByDate = async (date) => {
    try {
        const response = await axios.get(`${API_URL}/reservations/date/${date}`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Get upcoming reservations */
export const getUpcomingReservations = async () => {
    try {
        const response = await axios.get(`${API_URL}/reservations/upcoming`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Update reservation status — PATCH /api/reservations/{id}/status?status=CONFIRMED */
export const updateReservationStatus = async (id, status) => {
    try {
        const response = await axios.patch(
            `${API_URL}/reservations/${id}/status?status=${status}`,
            {},
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Cancel (soft-delete) a reservation — ADMIN only */
export const cancelReservation = async (id) => {
    try {
        const response = await axios.delete(`${API_URL}/reservations/${id}`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

// ─── AVAILABILITY ─────────────────────────────────────────────────────────────

/**
 * Check table availability for a given date, time, and party size.
 * Returns: { available, availableTables, bookedTableNumbers }
 */
export const checkAvailability = async (date, time, guests = 1) => {
    try {
        const params = new URLSearchParams({ date, time, guests });
        const response = await axios.get(
            `${API_URL}/reservations/availability?${params.toString()}`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

// ─── REMINDERS ────────────────────────────────────────────────────────────────

/** Get pending reminders, optionally filtered by date */
export const getReminders = async (date) => {
    try {
        const params = date ? `?date=${date}` : '';
        const response = await axios.get(`${API_URL}/reservations/reminders${params}`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Mark reminder as sent for a reservation */
export const markReminderSent = async (id) => {
    try {
        const response = await axios.patch(
            `${API_URL}/reservations/${id}/reminder-sent`,
            {},
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

// ─── WAITLIST ─────────────────────────────────────────────────────────────────

/** Add a customer to the waitlist */
export const addToWaitlist = async (data) => {
    try {
        const response = await axios.post(`${API_URL}/reservations/waitlist`, data, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Get waitlist — optional ?date & ?activeOnly filters */
export const getWaitlist = async ({ date, activeOnly = false } = {}) => {
    try {
        const params = new URLSearchParams();
        if (date) params.append('date', date);
        if (activeOnly) params.append('activeOnly', 'true');
        const response = await axios.get(
            `${API_URL}/reservations/waitlist?${params.toString()}`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Mark a waitlist entry as NOTIFIED */
export const notifyWaitlistEntry = async (id) => {
    try {
        const response = await axios.patch(
            `${API_URL}/reservations/waitlist/${id}/notify`,
            {},
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/** Convert waitlist entry to a reservation (seat the customer) */
export const seatWaitlistEntry = async (id, reservationPayload) => {
    try {
        const response = await axios.patch(
            `${API_URL}/reservations/waitlist/${id}/seat`,
            reservationPayload,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

// ─── HELPERS ──────────────────────────────────────────────────────────────────

/** Status display labels */
export const STATUS_LABELS = {
    PENDING: 'Pending',
    CONFIRMED: 'Confirmed',
    ARRIVED: 'Arrived',
    COMPLETED: 'Completed',
    NO_SHOW: 'No-Show',
    CANCELLED: 'Cancelled',
};

/** Status badge colours */
export const STATUS_COLORS = {
    PENDING: '#f59e0b',
    CONFIRMED: '#3b82f6',
    ARRIVED: '#8b5cf6',
    COMPLETED: '#10b981',
    NO_SHOW: '#ef4444',
    CANCELLED: '#6b7280',
};

/** Special occasion icons and display labels */
export const OCCASION_META = {
    BIRTHDAY: { icon: '🎂', label: 'Birthday', color: '#ec4899' },
    ANNIVERSARY: { icon: '💍', label: 'Anniversary', color: '#8b5cf6' },
    BUSINESS: { icon: '💼', label: 'Business', color: '#3b82f6' },
    DATE_NIGHT: { icon: '🕯️', label: 'Date Night', color: '#f97316' },
    OTHER: { icon: '✨', label: 'Other', color: '#6b7280' },
};

/** Allowed status transitions from a given status */
export const NEXT_STATUSES = {
    PENDING: ['CONFIRMED', 'CANCELLED', 'NO_SHOW'],
    CONFIRMED: ['ARRIVED', 'CANCELLED', 'NO_SHOW'],
    ARRIVED: ['COMPLETED', 'NO_SHOW'],
    COMPLETED: [],
    NO_SHOW: [],
    CANCELLED: [],
};

/** Generate hourly time slots from 10:00 to 22:00 */
export const generateTimeSlots = () => {
    const slots = [];
    for (let h = 10; h <= 22; h++) {
        slots.push(`${String(h).padStart(2, '0')}:00`);
        if (h < 22) slots.push(`${String(h).padStart(2, '0')}:30`);
    }
    return slots;
};

/** Format a LocalDate string for display */
export const formatDate = (dateStr) => {
    if (!dateStr) return '';
    const d = new Date(dateStr + 'T00:00:00');
    return d.toLocaleDateString('en-US', { weekday: 'short', month: 'short', day: 'numeric', year: 'numeric' });
};
