import React, { useState, useEffect, useCallback } from 'react';
import {
    getAllReservations,
    updateReservationStatus,
    cancelReservation,
    OCCASION_META,
    STATUS_COLORS,
    STATUS_LABELS,
    NEXT_STATUSES,
    formatDate,
} from '../services/reservationService';
import CreateReservationModal from '../components/CreateReservationModal';
import './ReservationListPage.css';

const STATUS_OPTIONS = ['ALL', 'PENDING', 'CONFIRMED', 'ARRIVED', 'COMPLETED', 'NO_SHOW', 'CANCELLED'];

/**
 * ReservationListPage
 *
 * Tabular list of all reservations with:
 *   - Filter by date range, status, search by name/phone
 *   - Status update buttons (inline)
 *   - Cancel button (ADMIN context — silently succeeds if role allows)
 *   - Special occasion icons
 *   - Create new via modal
 */
const ReservationListPage = () => {
    const [reservations, setReservations] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [statusFilter, setStatusFilter] = useState('ALL');
    const [dateFrom, setDateFrom] = useState('');
    const [dateTo, setDateTo] = useState('');
    const [search, setSearch] = useState('');
    const [updatingId, setUpdatingId] = useState(null);
    const [modalOpen, setModalOpen] = useState(false);

    const fetchAll = useCallback(async () => {
        setLoading(true);
        setError('');
        try {
            const res = await getAllReservations();
            setReservations(res.data || []);
        } catch (err) {
            setError(err?.error || 'Failed to load reservations.');
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => { fetchAll(); }, [fetchAll]);

    // ── Filtering ──────────────────────────────────────────────────────────────
    const filtered = reservations.filter(r => {
        if (statusFilter !== 'ALL' && r.status !== statusFilter) return false;
        if (dateFrom && r.date < dateFrom) return false;
        if (dateTo && r.date > dateTo) return false;
        if (search) {
            const q = search.toLowerCase();
            if (!r.customerName?.toLowerCase().includes(q) && !r.phone?.includes(q)) return false;
        }
        return true;
    });

    // ── Status update ──────────────────────────────────────────────────────────
    const handleStatusUpdate = async (id, newStatus) => {
        setUpdatingId(id);
        try {
            await updateReservationStatus(id, newStatus);
            await fetchAll();
        } catch (err) {
            alert(err?.error || `Failed to update status to ${newStatus}`);
        } finally {
            setUpdatingId(null);
        }
    };

    const handleCancel = async (id, customerName) => {
        if (!window.confirm(`Cancel reservation for ${customerName}?`)) return;
        setUpdatingId(id);
        try {
            await cancelReservation(id);
            await fetchAll();
        } catch (err) {
            alert(err?.error || 'Failed to cancel reservation.');
        } finally {
            setUpdatingId(null);
        }
    };

    const handleCreated = () => fetchAll();

    return (
        <div className="rlp-root">
            {/* Header */}
            <div className="rlp-header">
                <div className="rlp-header-left">
                    <div className="rlp-header-icon">📋</div>
                    <div>
                        <h1 className="rlp-title">Reservations</h1>
                        <p className="rlp-subtitle">{filtered.length} of {reservations.length} reservations</p>
                    </div>
                </div>
                <button className="rlp-new-btn" onClick={() => setModalOpen(true)}>
                    + New Reservation
                </button>
            </div>

            {/* Filters */}
            <div className="rlp-filters">
                <div className="rlp-search-wrap">
                    <span className="rlp-search-icon">🔍</span>
                    <input
                        className="rlp-search"
                        placeholder="Search by name or phone…"
                        value={search}
                        onChange={e => setSearch(e.target.value)}
                    />
                </div>

                <div className="rlp-filter-group">
                    <label>From</label>
                    <input type="date" value={dateFrom} onChange={e => setDateFrom(e.target.value)} />
                </div>

                <div className="rlp-filter-group">
                    <label>To</label>
                    <input type="date" value={dateTo} onChange={e => setDateTo(e.target.value)} />
                </div>

                {(search || dateFrom || dateTo || statusFilter !== 'ALL') && (
                    <button
                        className="rlp-clear-btn"
                        onClick={() => { setSearch(''); setDateFrom(''); setDateTo(''); setStatusFilter('ALL'); }}
                    >
                        ✕ Clear
                    </button>
                )}
            </div>

            {/* Status tabs */}
            <div className="rlp-status-tabs">
                {STATUS_OPTIONS.map(s => {
                    const count = s === 'ALL'
                        ? reservations.length
                        : reservations.filter(r => r.status === s).length;
                    return (
                        <button
                            key={s}
                            className={`rlp-tab ${statusFilter === s ? 'active' : ''}`}
                            style={statusFilter === s && s !== 'ALL'
                                ? { borderColor: STATUS_COLORS[s], color: STATUS_COLORS[s] }
                                : {}
                            }
                            onClick={() => setStatusFilter(s)}
                        >
                            {STATUS_LABELS[s] || s}
                            <span className="tab-count">{count}</span>
                        </button>
                    );
                })}
            </div>

            {/* Content */}
            {loading ? (
                <div className="rlp-loading">
                    <div className="rlp-spinner" />
                    <p>Loading reservations…</p>
                </div>
            ) : error ? (
                <div className="rlp-error">⚠️ {error}</div>
            ) : filtered.length === 0 ? (
                <div className="rlp-empty">
                    <span>🗓️</span>
                    <p>No reservations match your filters</p>
                </div>
            ) : (
                <div className="rlp-table-wrap">
                    <table className="rlp-table">
                        <thead>
                            <tr>
                                <th>Date & Time</th>
                                <th>Guest</th>
                                <th>Table</th>
                                <th>Guests</th>
                                <th>Occasion</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filtered
                                .sort((a, b) => `${b.date}${b.time}`.localeCompare(`${a.date}${a.time}`))
                                .map(r => (
                                    <ReservationRow
                                        key={r.id}
                                        r={r}
                                        isUpdating={updatingId === r.id}
                                        onStatusUpdate={handleStatusUpdate}
                                        onCancel={handleCancel}
                                    />
                                ))}
                        </tbody>
                    </table>
                </div>
            )}

            <CreateReservationModal
                isOpen={modalOpen}
                onClose={() => setModalOpen(false)}
                onCreated={handleCreated}
            />
        </div>
    );
};

/* ── Table Row ────────────────────────────────────────────────────────────── */
const ReservationRow = ({ r, isUpdating, onStatusUpdate, onCancel }) => {
    const meta = r.specialOccasion ? OCCASION_META[r.specialOccasion] : null;
    const statusColor = STATUS_COLORS[r.status] || '#6b7280';
    const nextStatuses = NEXT_STATUSES[r.status] || [];

    return (
        <tr className={isUpdating ? 'row-updating' : ''}>
            <td>
                <div className="row-date">{formatDate(r.date)}</div>
                <div className="row-time">{r.time?.slice(0, 5)}</div>
            </td>
            <td>
                <div className="row-name">{r.customerName}</div>
                <div className="row-phone">{r.phone}</div>
            </td>
            <td>
                <span className="row-table">T{r.tableNumber || '?'}</span>
            </td>
            <td>
                <span className="row-guests">👥 {r.guestCount}</span>
            </td>
            <td>
                {meta ? (
                    <span
                        className="row-occasion"
                        style={{ background: `${meta.color}20`, color: meta.color, borderColor: `${meta.color}44` }}
                    >
                        {meta.icon} {meta.label}
                    </span>
                ) : (
                    <span className="row-no-occasion">—</span>
                )}
            </td>
            <td>
                <span
                    className="row-status"
                    style={{ background: `${statusColor}20`, color: statusColor }}
                >
                    {STATUS_LABELS[r.status]}
                </span>
            </td>
            <td>
                <div className="row-actions">
                    {nextStatuses.map(ns => (
                        <button
                            key={ns}
                            className="action-btn"
                            style={{ borderColor: `${STATUS_COLORS[ns]}55`, color: STATUS_COLORS[ns] }}
                            onClick={() => onStatusUpdate(r.id, ns)}
                            disabled={isUpdating}
                        >
                            {STATUS_LABELS[ns]}
                        </button>
                    ))}
                    {!['COMPLETED', 'CANCELLED', 'NO_SHOW'].includes(r.status) && (
                        <button
                            className="action-btn cancel-action"
                            onClick={() => onCancel(r.id, r.customerName)}
                            disabled={isUpdating}
                        >
                            Cancel
                        </button>
                    )}
                </div>
            </td>
        </tr>
    );
};

export default ReservationListPage;
