import React, { useState, useEffect, useCallback } from 'react';
import {
    getWaitlist,
    addToWaitlist,
    notifyWaitlistEntry,
    seatWaitlistEntry,
    generateTimeSlots,
    formatDate,
} from '../services/reservationService';
import './WaitlistPage.css';

const WAITLIST_STATUS_META = {
    WAITING: { label: 'Waiting', color: '#f59e0b', icon: '⏳' },
    NOTIFIED: { label: 'Notified', color: '#3b82f6', icon: '📞' },
    SEATED: { label: 'Seated', color: '#10b981', icon: '✅' },
    EXPIRED: { label: 'Expired', color: '#6b7280', icon: '❌' },
    CANCELLED: { label: 'Cancelled', color: '#ef4444', icon: '🚫' },
};

/**
 * WaitlistPage
 *
 * Full waitlist management page:
 *   - View all waitlist entries with status filters
 *   - Add new customer to waitlist via inline form
 *   - Notify a customer (marks NOTIFIED)
 *   - Seat a customer (converts to reservation)
 */
const WaitlistPage = () => {
    const [entries, setEntries] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [activeOnly, setActiveOnly] = useState(true);
    const [dateFilter, setDateFilter] = useState('');
    const [showForm, setShowForm] = useState(false);
    const [actingId, setActingId] = useState(null);

    const today = new Date().toISOString().split('T')[0];
    const timeSlots = generateTimeSlots();

    const emptyForm = {
        customerName: '',
        phone: '',
        email: '',
        guestCount: 2,
        preferredDate: '',
        preferredTime: '',
        notes: '',
    };

    const [form, setForm] = useState(emptyForm);
    const [formErrors, setFormErrors] = useState({});
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState('');

    const fetchEntries = useCallback(async () => {
        setLoading(true);
        setError('');
        try {
            const res = await getWaitlist({ date: dateFilter || undefined, activeOnly });
            setEntries(res.data || []);
        } catch (err) {
            setError(err?.error || 'Failed to load waitlist.');
        } finally {
            setLoading(false);
        }
    }, [dateFilter, activeOnly]);

    useEffect(() => { fetchEntries(); }, [fetchEntries]);

    // ── Add to waitlist ────────────────────────────────────────────────────────
    const validateForm = () => {
        const e = {};
        if (!form.customerName.trim()) e.customerName = 'Required';
        if (!form.phone.trim()) e.phone = 'Required';
        if (form.guestCount < 1) e.guestCount = 'At least 1';
        setFormErrors(e);
        return Object.keys(e).length === 0;
    };

    const handleAddSubmit = async (ev) => {
        ev.preventDefault();
        if (!validateForm()) return;
        setSubmitting(true);
        setSubmitError('');
        try {
            await addToWaitlist({
                ...form,
                guestCount: Number(form.guestCount),
                preferredDate: form.preferredDate || null,
                preferredTime: form.preferredTime || null,
            });
            setForm(emptyForm);
            setShowForm(false);
            fetchEntries();
        } catch (err) {
            setSubmitError(err?.error || 'Failed to add to waitlist.');
        } finally {
            setSubmitting(false);
        }
    };

    // ── Notify ─────────────────────────────────────────────────────────────────
    const handleNotify = async (id) => {
        setActingId(id);
        try {
            await notifyWaitlistEntry(id);
            fetchEntries();
        } catch (err) {
            alert(err?.error || 'Failed to notify.');
        } finally {
            setActingId(null);
        }
    };

    // ── Seat ───────────────────────────────────────────────────────────────────
    const handleSeat = async (entry) => {
        const date = window.prompt('Reservation date (YYYY-MM-DD):', entry.preferredDate || today);
        if (!date) return;
        const time = window.prompt('Reservation time (HH:MM):', entry.preferredTime || '19:00');
        if (!time) return;

        setActingId(entry.id);
        try {
            await seatWaitlistEntry(entry.id, { date, time, tableNumber: 0 });
            fetchEntries();
        } catch (err) {
            alert(err?.error || 'Failed to seat customer.');
        } finally {
            setActingId(null);
        }
    };

    const setF = field => e => setForm(f => ({ ...f, [field]: e.target.value }));

    return (
        <div className="wlp-root">
            {/* Header */}
            <div className="wlp-header">
                <div className="wlp-header-left">
                    <div className="wlp-header-icon">⏳</div>
                    <div>
                        <h1 className="wlp-title">Waitlist</h1>
                        <p className="wlp-subtitle">
                            {entries.length} entr{entries.length !== 1 ? 'ies' : 'y'}
                            {activeOnly ? ' (active)' : ''}
                        </p>
                    </div>
                </div>
                <button className="wlp-add-btn" onClick={() => setShowForm(s => !s)}>
                    {showForm ? '✕ Close Form' : '+ Add to Waitlist'}
                </button>
            </div>

            {/* Inline Add Form */}
            {showForm && (
                <div className="wlp-form-card">
                    <h3 className="wlp-form-title">📝 New Waitlist Entry</h3>
                    <form onSubmit={handleAddSubmit}>
                        <div className="wlp-form-grid">
                            <div className="wlf-field">
                                <label>Full Name *</label>
                                <input
                                    placeholder="Jane Doe"
                                    value={form.customerName}
                                    onChange={setF('customerName')}
                                    className={formErrors.customerName ? 'fe' : ''}
                                />
                                {formErrors.customerName && <span className="fe-msg">{formErrors.customerName}</span>}
                            </div>
                            <div className="wlf-field">
                                <label>Phone *</label>
                                <input
                                    placeholder="+1 555-0200"
                                    value={form.phone}
                                    onChange={setF('phone')}
                                    className={formErrors.phone ? 'fe' : ''}
                                />
                                {formErrors.phone && <span className="fe-msg">{formErrors.phone}</span>}
                            </div>
                            <div className="wlf-field">
                                <label>Email</label>
                                <input
                                    type="email"
                                    placeholder="jane@example.com"
                                    value={form.email}
                                    onChange={setF('email')}
                                />
                            </div>
                            <div className="wlf-field">
                                <label>Guests *</label>
                                <input
                                    type="number"
                                    min={1}
                                    max={20}
                                    value={form.guestCount}
                                    onChange={setF('guestCount')}
                                    className={formErrors.guestCount ? 'fe' : ''}
                                />
                                {formErrors.guestCount && <span className="fe-msg">{formErrors.guestCount}</span>}
                            </div>
                            <div className="wlf-field">
                                <label>Preferred Date</label>
                                <input
                                    type="date"
                                    min={today}
                                    value={form.preferredDate}
                                    onChange={setF('preferredDate')}
                                />
                            </div>
                            <div className="wlf-field">
                                <label>Preferred Time</label>
                                <select value={form.preferredTime} onChange={setF('preferredTime')}>
                                    <option value="">Any time</option>
                                    {timeSlots.map(t => (
                                        <option key={t} value={t}>{t}</option>
                                    ))}
                                </select>
                            </div>
                            <div className="wlf-field wlf-full">
                                <label>Notes</label>
                                <input
                                    placeholder="Dietary requirements, accessibility…"
                                    value={form.notes}
                                    onChange={setF('notes')}
                                />
                            </div>
                        </div>
                        {submitError && <div className="wlp-form-error">⚠️ {submitError}</div>}
                        <div className="wlp-form-actions">
                            <button type="button" className="wlp-form-cancel" onClick={() => setShowForm(false)}>
                                Cancel
                            </button>
                            <button type="submit" className="wlp-form-submit" disabled={submitting}>
                                {submitting ? 'Adding…' : '✅ Add to Waitlist'}
                            </button>
                        </div>
                    </form>
                </div>
            )}

            {/* Filters */}
            <div className="wlp-filters">
                <div className="wlp-filter-group">
                    <label>Date</label>
                    <input
                        type="date"
                        value={dateFilter}
                        onChange={e => setDateFilter(e.target.value)}
                    />
                </div>
                <label className="wlp-toggle">
                    <input
                        type="checkbox"
                        checked={activeOnly}
                        onChange={e => setActiveOnly(e.target.checked)}
                    />
                    <span className="wlp-toggle-slider" />
                    Active only
                </label>
                {dateFilter && (
                    <button className="wlp-clear" onClick={() => setDateFilter('')}>✕ Clear date</button>
                )}
            </div>

            {/* Content */}
            {loading ? (
                <div className="wlp-loading"><div className="wlp-spinner" /><p>Loading…</p></div>
            ) : error ? (
                <div className="wlp-error">⚠️ {error}</div>
            ) : entries.length === 0 ? (
                <div className="wlp-empty">
                    <span>⏳</span>
                    <p>Waitlist is empty</p>
                </div>
            ) : (
                <div className="wlp-cards">
                    {entries.map(entry => (
                        <WaitlistCard
                            key={entry.id}
                            entry={entry}
                            isActing={actingId === entry.id}
                            onNotify={handleNotify}
                            onSeat={handleSeat}
                        />
                    ))}
                </div>
            )}
        </div>
    );
};

/* ── Waitlist Card ────────────────────────────────────────────────────────── */
const WaitlistCard = ({ entry, isActing, onNotify, onSeat }) => {
    const meta = WAITLIST_STATUS_META[entry.status] || { label: entry.status, color: '#6b7280', icon: '?' };

    return (
        <div className={`wl-card ${isActing ? 'wl-card-acting' : ''}`}>
            <div className="wl-card-left">
                <div className="wl-card-avatar">
                    {entry.customerName?.charAt(0)?.toUpperCase()}
                </div>
            </div>

            <div className="wl-card-body">
                <div className="wl-card-name-row">
                    <span className="wl-card-name">{entry.customerName}</span>
                    <span
                        className="wl-status-badge"
                        style={{ background: `${meta.color}20`, color: meta.color }}
                    >
                        {meta.icon} {meta.label}
                    </span>
                </div>
                <div className="wl-card-meta">
                    <span>📞 {entry.phone}</span>
                    <span>👥 {entry.guestCount} guests</span>
                    {entry.preferredDate && <span>🗓️ {formatDate(entry.preferredDate)}</span>}
                    {entry.preferredTime && <span>🕐 {entry.preferredTime?.slice(0, 5)}</span>}
                </div>
                {entry.notes && (
                    <div className="wl-card-notes">📝 {entry.notes}</div>
                )}
                <div className="wl-card-added">
                    Added {entry.addedAt ? new Date(entry.addedAt).toLocaleString('en-US', { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' }) : '—'}
                </div>
            </div>

            <div className="wl-card-actions">
                {entry.status === 'WAITING' && (
                    <button
                        className="wl-btn notify-btn"
                        onClick={() => onNotify(entry.id)}
                        disabled={isActing}
                    >
                        📞 Notify
                    </button>
                )}
                {['WAITING', 'NOTIFIED'].includes(entry.status) && (
                    <button
                        className="wl-btn seat-btn"
                        onClick={() => onSeat(entry)}
                        disabled={isActing}
                    >
                        🪑 Seat
                    </button>
                )}
            </div>
        </div>
    );
};

export default WaitlistPage;
