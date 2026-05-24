import React, { useState, useEffect, useCallback } from 'react';
import Calendar from 'react-calendar';
import 'react-calendar/dist/Calendar.css';
import {
    getAllReservations,
    getReservationsByDate,
    OCCASION_META,
    STATUS_COLORS,
    STATUS_LABELS,
    formatDate,
} from '../services/reservationService';
import CreateReservationModal from '../components/CreateReservationModal';
import './ReservationCalendarPage.css';

/**
 * ReservationCalendarPage
 *
 * Full monthly calendar view of all reservations.
 * - Tile dots indicate number of reservations per day
 * - Clicking a day loads that day's bookings in a side panel
 * - Special occasion badges and status chips per card
 * - "New Reservation" button opens CreateReservationModal
 */
const ReservationCalendarPage = () => {
    const [selectedDate, setSelectedDate] = useState(new Date());
    const [allReservations, setAllReservations] = useState([]);
    const [dayReservations, setDayReservations] = useState([]);
    const [loadingAll, setLoadingAll] = useState(true);
    const [loadingDay, setLoadingDay] = useState(false);
    const [modalOpen, setModalOpen] = useState(false);
    const [prefillDate, setPrefillDate] = useState('');

    // Load all reservations for dot annotations
    const fetchAll = useCallback(async () => {
        try {
            const res = await getAllReservations();
            setAllReservations(res.data || []);
        } catch {
            setAllReservations([]);
        } finally {
            setLoadingAll(false);
        }
    }, []);

    useEffect(() => { fetchAll(); }, [fetchAll]);

    // Load day reservations on date change
    const fetchDay = useCallback(async (date) => {
        setLoadingDay(true);
        const iso = toISO(date);
        try {
            const res = await getReservationsByDate(iso);
            setDayReservations(res.data || []);
        } catch {
            setDayReservations([]);
        } finally {
            setLoadingDay(false);
        }
    }, []);

    useEffect(() => {
        fetchDay(selectedDate);
    }, [selectedDate, fetchDay]);

    // Group reservations by date for dot indicators
    const countByDate = {};
    allReservations.forEach(r => {
        const key = r.date;
        countByDate[key] = (countByDate[key] || 0) + 1;
    });

    // Count active (non-terminal) reservations
    const activeCountByDate = {};
    allReservations
        .filter(r => ['PENDING', 'CONFIRMED', 'ARRIVED'].includes(r.status))
        .forEach(r => {
            const key = r.date;
            activeCountByDate[key] = (activeCountByDate[key] || 0) + 1;
        });

    const toISO = (date) => date.toISOString().split('T')[0];

    const handleDayChange = (date) => {
        setSelectedDate(date);
    };

    const handleNewReservation = () => {
        setPrefillDate(toISO(selectedDate));
        setModalOpen(true);
    };

    const handleCreated = () => {
        fetchAll();
        fetchDay(selectedDate);
    };

    // Calendar tile content — dots below the date number
    const tileContent = ({ date, view }) => {
        if (view !== 'month') return null;
        const iso = toISO(date);
        const count = activeCountByDate[iso];
        if (!count) return null;
        return (
            <div className="cal-tile-dots">
                {Array.from({ length: Math.min(count, 5) }).map((_, i) => (
                    <span key={i} className="cal-dot" />
                ))}
                {count > 5 && <span className="cal-dot-extra">+{count - 5}</span>}
            </div>
        );
    };

    // Calendar tile class — colour-code days
    const tileClassName = ({ date, view }) => {
        if (view !== 'month') return '';
        const iso = toISO(date);
        if (countByDate[iso]) return 'cal-tile-has-res';
        return '';
    };

    const selectedISO = toISO(selectedDate);

    return (
        <div className="rcp-root">
            {/* Page header */}
            <div className="rcp-header">
                <div className="rcp-header-left">
                    <div className="rcp-header-icon">📅</div>
                    <div>
                        <h1 className="rcp-title">Reservation Calendar</h1>
                        <p className="rcp-subtitle">Monthly view of all bookings</p>
                    </div>
                </div>
                <button className="rcp-new-btn" onClick={handleNewReservation}>
                    + New Reservation
                </button>
            </div>

            <div className="rcp-body">
                {/* ── Calendar ── */}
                <div className="rcp-calendar-wrap">
                    {loadingAll && <div className="rcp-loading-bar" />}
                    <Calendar
                        onChange={handleDayChange}
                        value={selectedDate}
                        tileContent={tileContent}
                        tileClassName={tileClassName}
                        className="rcp-calendar"
                    />

                    {/* Legend */}
                    <div className="rcp-legend">
                        <span className="legend-item">
                            <span className="cal-dot" /> Active bookings
                        </span>
                        <span className="legend-item">
                            <span className="legend-hl" /> Has reservations
                        </span>
                    </div>
                </div>

                {/* ── Day Detail Panel ── */}
                <div className="rcp-panel">
                    <div className="rcp-panel-header">
                        <h2 className="rcp-panel-date">{formatDate(selectedISO)}</h2>
                        <span className="rcp-panel-count">
                            {dayReservations.length} reservation{dayReservations.length !== 1 ? 's' : ''}
                        </span>
                    </div>

                    {loadingDay ? (
                        <div className="rcp-day-loading">
                            <div className="rcp-spinner" />
                            <p>Loading reservations…</p>
                        </div>
                    ) : dayReservations.length === 0 ? (
                        <div className="rcp-empty">
                            <span className="rcp-empty-icon">🗓️</span>
                            <p>No reservations for this day</p>
                            <button className="rcp-empty-btn" onClick={handleNewReservation}>
                                + Book a table
                            </button>
                        </div>
                    ) : (
                        <div className="rcp-cards">
                            {dayReservations
                                .sort((a, b) => a.time?.localeCompare(b.time))
                                .map(r => (
                                    <ReservationCard key={r.id} reservation={r} />
                                ))}
                        </div>
                    )}
                </div>
            </div>

            <CreateReservationModal
                isOpen={modalOpen}
                onClose={() => setModalOpen(false)}
                onCreated={handleCreated}
                prefillDate={prefillDate}
            />
        </div>
    );
};

/* ── Reservation Card ─────────────────────────────────────────────────────── */
const ReservationCard = ({ reservation: r }) => {
    const meta = r.specialOccasion ? OCCASION_META[r.specialOccasion] : null;
    const statusColor = STATUS_COLORS[r.status] || '#6b7280';

    return (
        <div className="r-card">
            <div className="r-card-left">
                <div className="r-card-time">{r.time?.slice(0, 5)}</div>
                <div className="r-card-table">T{r.tableNumber || '?'}</div>
            </div>
            <div className="r-card-body">
                <div className="r-card-name-row">
                    <span className="r-card-name">{r.customerName}</span>
                    {meta && (
                        <span
                            className="r-occasion-badge"
                            style={{ background: `${meta.color}22`, color: meta.color, borderColor: `${meta.color}55` }}
                        >
                            {meta.icon} {meta.label}
                        </span>
                    )}
                </div>
                <div className="r-card-meta">
                    <span>👥 {r.guestCount} guests</span>
                    <span>📞 {r.phone}</span>
                </div>
            </div>
            <div
                className="r-card-status"
                style={{ background: `${statusColor}22`, color: statusColor }}
            >
                {STATUS_LABELS[r.status]}
            </div>
        </div>
    );
};

export default ReservationCalendarPage;
