import React, { useState, useCallback } from 'react';
import { checkAvailability, generateTimeSlots } from '../services/reservationService';
import './AvailabilityChecker.css';

/**
 * AvailabilityChecker
 * Renders a compact panel where staff can check table slots in real-time.
 * Calls GET /api/reservations/availability and shows available / booked tables.
 *
 * Props:
 *   onSlotSelect({ date, time, guests, tableNumber }) – optional callback
 *     fired when the user picks an available table from results.
 */
const AvailabilityChecker = ({ onSlotSelect }) => {
    const today = new Date().toISOString().split('T')[0];
    const [date, setDate] = useState(today);
    const [time, setTime] = useState('19:00');
    const [guests, setGuests] = useState(2);
    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const timeSlots = generateTimeSlots();

    const handleCheck = useCallback(async () => {
        if (!date || !time) {
            setError('Please select a date and time.');
            return;
        }
        setLoading(true);
        setError('');
        setResult(null);
        try {
            const res = await checkAvailability(date, time, guests);
            setResult(res.data);
        } catch (err) {
            setError(err?.error || 'Could not check availability. Please try again.');
        } finally {
            setLoading(false);
        }
    }, [date, time, guests]);

    const handleTablePick = (tableNumber) => {
        if (onSlotSelect) onSlotSelect({ date, time, guests, tableNumber });
    };

    return (
        <div className="avail-checker">
            <div className="avail-header">
                <span className="avail-icon">🔍</span>
                <h3>Check Availability</h3>
            </div>

            <div className="avail-form">
                <div className="avail-field">
                    <label>Date</label>
                    <input
                        type="date"
                        value={date}
                        min={today}
                        onChange={e => setDate(e.target.value)}
                    />
                </div>

                <div className="avail-field">
                    <label>Time</label>
                    <select value={time} onChange={e => setTime(e.target.value)}>
                        {timeSlots.map(t => (
                            <option key={t} value={t}>{t}</option>
                        ))}
                    </select>
                </div>

                <div className="avail-field">
                    <label>Guests</label>
                    <input
                        type="number"
                        value={guests}
                        min={1}
                        max={20}
                        onChange={e => setGuests(Number(e.target.value))}
                    />
                </div>

                <button
                    className="avail-btn"
                    onClick={handleCheck}
                    disabled={loading}
                >
                    {loading ? (
                        <span className="avail-spinner" />
                    ) : (
                        'Check Now'
                    )}
                </button>
            </div>

            {error && <div className="avail-error">⚠️ {error}</div>}

            {result && (
                <div className={`avail-result ${result.available ? 'avail-ok' : 'avail-full'}`}>
                    <div className="avail-status-row">
                        <span className="avail-status-icon">
                            {result.available ? '✅' : '❌'}
                        </span>
                        <span className="avail-status-text">
                            {result.available
                                ? `${result.availableTables?.length || 0} table(s) available`
                                : 'No tables available for this slot'}
                        </span>
                    </div>

                    {result.available && result.availableTables?.length > 0 && (
                        <div className="avail-tables">
                            <p className="avail-tables-label">Available tables:</p>
                            <div className="avail-table-chips">
                                {result.availableTables.map(t => (
                                    <button
                                        key={t.tableNumber}
                                        className="avail-table-chip"
                                        onClick={() => handleTablePick(t.tableNumber)}
                                        title={`Capacity: ${t.capacity}`}
                                    >
                                        🪑 Table {t.tableNumber}
                                        <span className="chip-cap">cap. {t.capacity}</span>
                                    </button>
                                ))}
                            </div>
                        </div>
                    )}

                    {result.bookedTableNumbers?.length > 0 && (
                        <div className="avail-booked">
                            <p className="avail-tables-label">Already booked: {result.bookedTableNumbers.join(', ')}</p>
                        </div>
                    )}
                </div>
            )}
        </div>
    );
};

export default AvailabilityChecker;
