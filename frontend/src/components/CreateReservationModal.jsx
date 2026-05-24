import React, { useState, useEffect, useCallback } from 'react';
import {
    createReservation,
    checkAvailability,
    generateTimeSlots,
    OCCASION_META,
} from '../services/reservationService';
import './CreateReservationModal.css';

const OCCASIONS = ['BIRTHDAY', 'ANNIVERSARY', 'BUSINESS', 'DATE_NIGHT', 'OTHER'];

/**
 * CreateReservationModal
 *
 * A slide-in modal for booking a new table reservation.
 * Features:
 *   - Date / time picker with hourly slots
 *   - Real-time availability check (debounced)
 *   - Special occasion selector with icons
 *   - Full form validation
 *
 * Props:
 *   isOpen   – boolean
 *   onClose  – fn()
 *   onCreated – fn(reservation)
 *   prefillDate – optional ISO date string
 *   prefillTime – optional HH:mm string
 *   prefillTable – optional int
 */
const CreateReservationModal = ({
    isOpen,
    onClose,
    onCreated,
    prefillDate = '',
    prefillTime = '',
    prefillTable = 0,
}) => {
    const today = new Date().toISOString().split('T')[0];

    const empty = {
        customerName: '',
        phone: '',
        email: '',
        date: prefillDate || '',
        time: prefillTime || '19:00',
        guestCount: 2,
        tableNumber: prefillTable || 0,
        specialOccasion: '',
        occasionNotes: '',
        notes: '',
    };

    const [form, setForm] = useState(empty);
    const [errors, setErrors] = useState({});
    const [avail, setAvail] = useState(null);
    const [availLoading, setAvailLoading] = useState(false);
    const [submitting, setSubmitting] = useState(false);
    const [submitError, setSubmitError] = useState('');

    const timeSlots = generateTimeSlots();

    // Reset when opened
    useEffect(() => {
        if (isOpen) {
            setForm({ ...empty, date: prefillDate || '', time: prefillTime || '19:00', tableNumber: prefillTable || 0 });
            setErrors({});
            setAvail(null);
            setSubmitError('');
        }
        // eslint-disable-next-line
    }, [isOpen, prefillDate, prefillTime, prefillTable]);

    // Auto-check availability when date/time/guests change
    useEffect(() => {
        if (!form.date || !form.time || !isOpen) return;
        const timer = setTimeout(async () => {
            setAvailLoading(true);
            try {
                const res = await checkAvailability(form.date, form.time, form.guestCount);
                setAvail(res.data);
            } catch {
                setAvail(null);
            } finally {
                setAvailLoading(false);
            }
        }, 600);
        return () => clearTimeout(timer);
    }, [form.date, form.time, form.guestCount, isOpen]);

    const set = (field) => (e) =>
        setForm((f) => ({ ...f, [field]: e.target.value }));

    const setNum = (field) => (e) =>
        setForm((f) => ({ ...f, [field]: Number(e.target.value) }));

    const validate = () => {
        const e = {};
        if (!form.customerName.trim()) e.customerName = 'Name is required';
        if (!form.phone.trim()) e.phone = 'Phone is required';
        if (!form.date) e.date = 'Date is required';
        if (form.date && form.date <= today) e.date = 'Date must be in the future';
        if (!form.time) e.time = 'Time is required';
        if (form.guestCount < 1) e.guestCount = 'At least 1 guest required';
        if (form.email && !/\S+@\S+\.\S+/.test(form.email)) e.email = 'Invalid email';
        setErrors(e);
        return Object.keys(e).length === 0;
    };

    const handleSubmit = useCallback(async (e) => {
        e.preventDefault();
        if (!validate()) return;
        setSubmitting(true);
        setSubmitError('');
        try {
            const payload = {
                ...form,
                guestCount: Number(form.guestCount),
                tableNumber: Number(form.tableNumber),
                specialOccasion: form.specialOccasion || null,
            };
            const res = await createReservation(payload);
            onCreated?.(res.data);
            onClose();
        } catch (err) {
            setSubmitError(err?.error || 'Failed to create reservation. Please try again.');
        } finally {
            setSubmitting(false);
        }
    }, [form, onClose, onCreated]);

    if (!isOpen) return null;

    return (
        <div className="crm-overlay" onClick={(e) => e.target === e.currentTarget && onClose()}>
            <div className="crm-drawer">
                {/* Header */}
                <div className="crm-header">
                    <div className="crm-header-left">
                        <div className="crm-header-icon">📅</div>
                        <div>
                            <h2 className="crm-title">New Reservation</h2>
                            <p className="crm-subtitle">Book a table for your guest</p>
                        </div>
                    </div>
                    <button className="crm-close" onClick={onClose}>✕</button>
                </div>

                <form className="crm-form" onSubmit={handleSubmit}>
                    {/* ── Guest Info ── */}
                    <section className="crm-section">
                        <h4 className="crm-section-title">👤 Guest Information</h4>
                        <div className="crm-row-2">
                            <div className="crm-field">
                                <label>Full Name *</label>
                                <input
                                    placeholder="John Smith"
                                    value={form.customerName}
                                    onChange={set('customerName')}
                                    className={errors.customerName ? 'input-error' : ''}
                                />
                                {errors.customerName && <span className="field-error">{errors.customerName}</span>}
                            </div>
                            <div className="crm-field">
                                <label>Phone *</label>
                                <input
                                    placeholder="+1 555-0100"
                                    value={form.phone}
                                    onChange={set('phone')}
                                    className={errors.phone ? 'input-error' : ''}
                                />
                                {errors.phone && <span className="field-error">{errors.phone}</span>}
                            </div>
                        </div>
                        <div className="crm-field">
                            <label>Email</label>
                            <input
                                type="email"
                                placeholder="john@example.com"
                                value={form.email}
                                onChange={set('email')}
                                className={errors.email ? 'input-error' : ''}
                            />
                            {errors.email && <span className="field-error">{errors.email}</span>}
                        </div>
                    </section>

                    {/* ── Booking Details ── */}
                    <section className="crm-section">
                        <h4 className="crm-section-title">🗓️ Booking Details</h4>
                        <div className="crm-row-3">
                            <div className="crm-field">
                                <label>Date *</label>
                                <input
                                    type="date"
                                    value={form.date}
                                    min={today}
                                    onChange={set('date')}
                                    className={errors.date ? 'input-error' : ''}
                                />
                                {errors.date && <span className="field-error">{errors.date}</span>}
                            </div>
                            <div className="crm-field">
                                <label>Time *</label>
                                <select value={form.time} onChange={set('time')}>
                                    {timeSlots.map(t => (
                                        <option key={t} value={t}>{t}</option>
                                    ))}
                                </select>
                                {errors.time && <span className="field-error">{errors.time}</span>}
                            </div>
                            <div className="crm-field">
                                <label>Guests *</label>
                                <input
                                    type="number"
                                    min={1}
                                    max={20}
                                    value={form.guestCount}
                                    onChange={setNum('guestCount')}
                                    className={errors.guestCount ? 'input-error' : ''}
                                />
                                {errors.guestCount && <span className="field-error">{errors.guestCount}</span>}
                            </div>
                        </div>

                        {/* Availability indicator */}
                        {form.date && form.time && (
                            <div className={`crm-avail ${avail === null ? '' : avail.available ? 'avail-yes' : 'avail-no'}`}>
                                {availLoading ? (
                                    <><span className="mini-spin" /> Checking availability…</>
                                ) : avail === null ? (
                                    <span className="avail-neutral">Select date & time to check</span>
                                ) : avail.available ? (
                                    <><span>✅</span> {avail.availableTables?.length} table(s) available</>
                                ) : (
                                    <><span>❌</span> No tables available for this slot</>
                                )}
                            </div>
                        )}

                        <div className="crm-field">
                            <label>Table Number <span className="optional">(0 = auto-assign)</span></label>
                            <input
                                type="number"
                                min={0}
                                max={50}
                                value={form.tableNumber}
                                onChange={setNum('tableNumber')}
                            />
                            {/* Available table shortcuts */}
                            {avail?.available && avail.availableTables?.length > 0 && (
                                <div className="crm-table-shortcuts">
                                    {avail.availableTables.slice(0, 6).map(t => (
                                        <button
                                            type="button"
                                            key={t.tableNumber}
                                            className={`table-shortcut ${form.tableNumber === t.tableNumber ? 'active' : ''}`}
                                            onClick={() => setForm(f => ({ ...f, tableNumber: t.tableNumber }))}
                                        >
                                            🪑 {t.tableNumber}
                                        </button>
                                    ))}
                                </div>
                            )}
                        </div>
                    </section>

                    {/* ── Special Occasion ── */}
                    <section className="crm-section">
                        <h4 className="crm-section-title">🎉 Special Occasion</h4>
                        <div className="crm-occasion-grid">
                            <button
                                type="button"
                                className={`occasion-btn ${form.specialOccasion === '' ? 'active' : ''}`}
                                onClick={() => setForm(f => ({ ...f, specialOccasion: '' }))}
                            >
                                None
                            </button>
                            {OCCASIONS.map(occ => {
                                const meta = OCCASION_META[occ];
                                return (
                                    <button
                                        type="button"
                                        key={occ}
                                        className={`occasion-btn ${form.specialOccasion === occ ? 'active' : ''}`}
                                        style={form.specialOccasion === occ ? { borderColor: meta.color, color: meta.color } : {}}
                                        onClick={() => setForm(f => ({ ...f, specialOccasion: occ }))}
                                    >
                                        {meta.icon} {meta.label}
                                    </button>
                                );
                            })}
                        </div>
                        {form.specialOccasion && (
                            <div className="crm-field" style={{ marginTop: 12 }}>
                                <label>Occasion Notes</label>
                                <input
                                    placeholder="e.g. Surprise cake at dessert…"
                                    value={form.occasionNotes}
                                    onChange={set('occasionNotes')}
                                />
                            </div>
                        )}
                    </section>

                    {/* ── Additional Notes ── */}
                    <section className="crm-section">
                        <h4 className="crm-section-title">📝 Notes</h4>
                        <div className="crm-field">
                            <textarea
                                rows={3}
                                placeholder="Dietary requirements, seating preferences…"
                                value={form.notes}
                                onChange={set('notes')}
                            />
                        </div>
                    </section>

                    {submitError && <div className="crm-submit-error">⚠️ {submitError}</div>}

                    <div className="crm-actions">
                        <button type="button" className="crm-cancel-btn" onClick={onClose}>
                            Cancel
                        </button>
                        <button type="submit" className="crm-submit-btn" disabled={submitting}>
                            {submitting ? <><span className="mini-spin" /> Creating…</> : '✅ Create Reservation'}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default CreateReservationModal;
