import React, { useState, useEffect, useCallback } from 'react';
import {
    getAllOrders,
    updateOrderStatus,
    cancelOrder,
    getStatusColor,
    getStatusDisplay,
    formatCurrency,
    formatDateTime
} from '../services/orderService';
import './OrderHistoryPage.css';

const STATUS_OPTIONS = ['ALL', 'PENDING', 'COOKING', 'SERVED', 'PAID', 'CANCELLED'];

const OrderHistoryPage = () => {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [filters, setFilters] = useState({
        status: 'ALL',
        startDate: '',
        endDate: '',
        waiterUsername: '',
        tableNumber: ''
    });
    const [sort, setSort] = useState({ field: 'createdAt', dir: 'desc' });
    const [expandedOrder, setExpandedOrder] = useState(null);
    const [notification, setNotification] = useState(null);
    const [page, setPage] = useState(1);
    const PAGE_SIZE = 10;

    const showNotification = (message, type = 'success') => {
        setNotification({ message, type });
        setTimeout(() => setNotification(null), 3500);
    };

    const loadOrders = useCallback(async () => {
        setLoading(true);
        try {
            const apiFilters = {};
            if (filters.status !== 'ALL') apiFilters.status = filters.status;
            if (filters.startDate) apiFilters.startDate = `${filters.startDate}T00:00:00`;
            if (filters.endDate) apiFilters.endDate = `${filters.endDate}T23:59:59`;
            if (filters.waiterUsername) apiFilters.waiterUsername = filters.waiterUsername;
            if (filters.tableNumber) apiFilters.tableNumber = filters.tableNumber;

            const result = await getAllOrders(apiFilters);
            setOrders(result.data || []);
            setPage(1);
        } catch (err) {
            showNotification('Failed to load orders', 'error');
        } finally {
            setLoading(false);
        }
    }, [filters]);

    useEffect(() => { loadOrders(); }, [loadOrders]);

    const handleFilterChange = (key, value) => {
        setFilters(prev => ({ ...prev, [key]: value }));
    };

    const clearFilters = () => {
        setFilters({ status: 'ALL', startDate: '', endDate: '', waiterUsername: '', tableNumber: '' });
    };

    const handleSort = (field) => {
        setSort(prev =>
            prev.field === field
                ? { field, dir: prev.dir === 'asc' ? 'desc' : 'asc' }
                : { field, dir: 'desc' }
        );
    };

    const handleMarkPaid = async (orderId) => {
        try {
            const username = localStorage.getItem('username') || 'staff';
            await updateOrderStatus(orderId, 'PAID', username);
            showNotification('Order marked as PAID ✓');
            loadOrders();
        } catch (err) {
            showNotification(err.error || 'Failed to update status', 'error');
        }
    };

    const handleCancel = async (orderId) => {
        if (!window.confirm('Cancel this order?')) return;
        try {
            const username = localStorage.getItem('username') || 'staff';
            await cancelOrder(orderId, username);
            showNotification('Order cancelled');
            loadOrders();
        } catch (err) {
            showNotification(err.error || 'Failed to cancel order', 'error');
        }
    };

    const sortedOrders = [...orders].sort((a, b) => {
        let av = a[sort.field], bv = b[sort.field];
        if (sort.field === 'createdAt') {
            av = new Date(av); bv = new Date(bv);
        }
        if (sort.field === 'totalAmount') {
            av = parseFloat(av); bv = parseFloat(bv);
        }
        if (av < bv) return sort.dir === 'asc' ? -1 : 1;
        if (av > bv) return sort.dir === 'asc' ? 1 : -1;
        return 0;
    });

    const totalPages = Math.ceil(sortedOrders.length / PAGE_SIZE);
    const pageOrders = sortedOrders.slice((page - 1) * PAGE_SIZE, page * PAGE_SIZE);

    const SortIcon = ({ field }) => (
        <span className={`sort-icon ${sort.field === field ? 'active' : ''}`}>
            {sort.field === field ? (sort.dir === 'asc' ? ' ▲' : ' ▼') : ' ⇅'}
        </span>
    );

    return (
        <div className="history-page">
            {notification && (
                <div className={`notification notification-${notification.type}`}>
                    {notification.message}
                </div>
            )}

            {/* Header */}
            <div className="history-header">
                <div>
                    <h1 className="history-title">
                        <span className="title-icon">📋</span>
                        Order History
                    </h1>
                    <p className="history-subtitle">
                        {orders.length} order{orders.length !== 1 ? 's' : ''} found
                    </p>
                </div>
                <button className="refresh-btn" onClick={loadOrders} title="Refresh">
                    🔃 Refresh
                </button>
            </div>

            {/* Filters */}
            <div className="filter-panel">
                <div className="filter-grid">
                    {/* Status */}
                    <div className="filter-item">
                        <label>Status</label>
                        <select
                            value={filters.status}
                            onChange={e => handleFilterChange('status', e.target.value)}
                        >
                            {STATUS_OPTIONS.map(s => (
                                <option key={s} value={s}>{s === 'ALL' ? 'All Statuses' : getStatusDisplay(s)}</option>
                            ))}
                        </select>
                    </div>

                    {/* Date Range */}
                    <div className="filter-item">
                        <label>From Date</label>
                        <input
                            type="date"
                            value={filters.startDate}
                            onChange={e => handleFilterChange('startDate', e.target.value)}
                        />
                    </div>
                    <div className="filter-item">
                        <label>To Date</label>
                        <input
                            type="date"
                            value={filters.endDate}
                            onChange={e => handleFilterChange('endDate', e.target.value)}
                        />
                    </div>

                    {/* Waiter */}
                    <div className="filter-item">
                        <label>Waiter</label>
                        <input
                            type="text"
                            placeholder="Username..."
                            value={filters.waiterUsername}
                            onChange={e => handleFilterChange('waiterUsername', e.target.value)}
                        />
                    </div>

                    {/* Table */}
                    <div className="filter-item">
                        <label>Table #</label>
                        <input
                            type="number"
                            placeholder="e.g. 5"
                            value={filters.tableNumber}
                            onChange={e => handleFilterChange('tableNumber', e.target.value)}
                        />
                    </div>
                </div>

                <div className="filter-actions">
                    <button className="apply-btn" onClick={loadOrders}>
                        🔍 Apply Filters
                    </button>
                    <button className="clear-btn" onClick={clearFilters}>
                        ✖ Clear
                    </button>
                </div>
            </div>

            {/* Summary Cards */}
            <div className="summary-strip">
                {['PENDING', 'COOKING', 'SERVED', 'PAID', 'CANCELLED'].map(s => (
                    <div key={s} className="summary-card" style={{ borderColor: getStatusColor(s) }}>
                        <span className="summary-count">
                            {orders.filter(o => o.status === s).length}
                        </span>
                        <span className="summary-label" style={{ color: getStatusColor(s) }}>
                            {getStatusDisplay(s)}
                        </span>
                    </div>
                ))}
            </div>

            {/* Table */}
            {loading ? (
                <div className="history-loading">
                    <div className="spinner-large"></div>
                    <p>Loading order history...</p>
                </div>
            ) : orders.length === 0 ? (
                <div className="history-empty">
                    <span className="empty-icon">📭</span>
                    <h3>No orders found</h3>
                    <p>Try adjusting your filters</p>
                </div>
            ) : (
                <>
                    <div className="table-wrapper">
                        <table className="history-table">
                            <thead>
                                <tr>
                                    <th onClick={() => handleSort('id')}>Order ID <SortIcon field="id" /></th>
                                    <th onClick={() => handleSort('tableNumber')}>Table <SortIcon field="tableNumber" /></th>
                                    <th>Waiter</th>
                                    <th>Items</th>
                                    <th onClick={() => handleSort('totalAmount')}>Total <SortIcon field="totalAmount" /></th>
                                    <th>Status</th>
                                    <th onClick={() => handleSort('createdAt')}>Created <SortIcon field="createdAt" /></th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                {pageOrders.map(order => (
                                    <React.Fragment key={order.id}>
                                        <tr
                                            className={`order-row ${expandedOrder === order.id ? 'expanded' : ''}`}
                                            onClick={() => setExpandedOrder(expandedOrder === order.id ? null : order.id)}
                                        >
                                            <td className="order-id-cell">
                                                <span className="order-id">#{order.id?.slice(-8)}</span>
                                            </td>
                                            <td>
                                                <span className="table-badge">T{order.tableNumber}</span>
                                            </td>
                                            <td className="waiter-cell">
                                                <span className="waiter-icon">👔</span>
                                                {order.waiterUsername}
                                            </td>
                                            <td>
                                                <span className="item-count">{order.items?.length || 0} items</span>
                                            </td>
                                            <td className="amount-cell">
                                                {formatCurrency(order.totalAmount)}
                                            </td>
                                            <td>
                                                <span
                                                    className="status-badge"
                                                    style={{ backgroundColor: getStatusColor(order.status) }}
                                                >
                                                    {getStatusDisplay(order.status)}
                                                </span>
                                            </td>
                                            <td className="date-cell">
                                                {formatDateTime(order.createdAt)}
                                            </td>
                                            <td className="actions-cell" onClick={e => e.stopPropagation()}>
                                                <div className="row-actions">
                                                    {order.status === 'SERVED' && (
                                                        <button
                                                            className="action-btn paid-btn"
                                                            onClick={() => handleMarkPaid(order.id)}
                                                            title="Mark as Paid"
                                                        >
                                                            💳 Paid
                                                        </button>
                                                    )}
                                                    {['PENDING', 'COOKING'].includes(order.status) && (
                                                        <button
                                                            className="action-btn cancel-btn"
                                                            onClick={() => handleCancel(order.id)}
                                                            title="Cancel Order"
                                                        >
                                                            ✖
                                                        </button>
                                                    )}
                                                    <button
                                                        className="action-btn expand-btn"
                                                        title="View Details"
                                                    >
                                                        {expandedOrder === order.id ? '▲' : '▼'}
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>

                                        {/* Expanded Row */}
                                        {expandedOrder === order.id && (
                                            <tr className="detail-row">
                                                <td colSpan={8}>
                                                    <div className="order-detail-panel">
                                                        <div className="detail-grid">
                                                            {/* Items */}
                                                            <div className="detail-section">
                                                                <h4>📦 Order Items</h4>
                                                                <ul className="detail-items">
                                                                    {order.items?.map((item, i) => (
                                                                        <li key={i} className="detail-item">
                                                                            <span className="d-qty">{item.quantity}×</span>
                                                                            <div className="d-info">
                                                                                <span className="d-name">{item.menuItemName}</span>
                                                                                {item.specialInstructions && (
                                                                                    <span className="d-instr">📝 {item.specialInstructions}</span>
                                                                                )}
                                                                            </div>
                                                                            <span className="d-price">{formatCurrency(item.price * item.quantity)}</span>
                                                                        </li>
                                                                    ))}
                                                                </ul>
                                                            </div>

                                                            {/* Meta */}
                                                            <div className="detail-section">
                                                                <h4>ℹ️ Details</h4>
                                                                <div className="meta-list">
                                                                    {order.customerName && (
                                                                        <div className="meta-row">
                                                                            <span>Customer</span>
                                                                            <span>{order.customerName}</span>
                                                                        </div>
                                                                    )}
                                                                    <div className="meta-row">
                                                                        <span>Updated</span>
                                                                        <span>{formatDateTime(order.updatedAt)}</span>
                                                                    </div>
                                                                    {order.notes && (
                                                                        <div className="meta-row notes-row">
                                                                            <span>Notes</span>
                                                                            <span>{order.notes}</span>
                                                                        </div>
                                                                    )}
                                                                </div>
                                                                <div className="detail-total">
                                                                    <span>Total</span>
                                                                    <span className="total-big">{formatCurrency(order.totalAmount)}</span>
                                                                </div>
                                                            </div>

                                                            {/* Status History */}
                                                            {order.statusHistory?.length > 0 && (
                                                                <div className="detail-section full-width">
                                                                    <h4>🕐 Status History</h4>
                                                                    <div className="status-timeline">
                                                                        {order.statusHistory.map((change, i) => (
                                                                            <div key={i} className="timeline-event">
                                                                                <span
                                                                                    className="timeline-dot"
                                                                                    style={{ background: getStatusColor(change.toStatus) }}
                                                                                />
                                                                                <div className="timeline-info">
                                                                                    <span className="timeline-transition">
                                                                                        {getStatusDisplay(change.fromStatus)} →{' '}
                                                                                        <strong style={{ color: getStatusColor(change.toStatus) }}>
                                                                                            {getStatusDisplay(change.toStatus)}
                                                                                        </strong>
                                                                                    </span>
                                                                                    <span className="timeline-by">
                                                                                        by {change.changedBy} · {formatDateTime(change.changedAt)}
                                                                                    </span>
                                                                                </div>
                                                                            </div>
                                                                        ))}
                                                                    </div>
                                                                </div>
                                                            )}
                                                        </div>
                                                    </div>
                                                </td>
                                            </tr>
                                        )}
                                    </React.Fragment>
                                ))}
                            </tbody>
                        </table>
                    </div>

                    {/* Pagination */}
                    {totalPages > 1 && (
                        <div className="pagination">
                            <button
                                className="page-btn"
                                onClick={() => setPage(p => Math.max(1, p - 1))}
                                disabled={page === 1}
                            >
                                ← Prev
                            </button>
                            <div className="page-numbers">
                                {Array.from({ length: totalPages }, (_, i) => i + 1)
                                    .filter(p => p === 1 || p === totalPages || Math.abs(p - page) <= 2)
                                    .reduce((acc, p, idx, arr) => {
                                        if (idx > 0 && p - arr[idx - 1] > 1) acc.push('...');
                                        acc.push(p);
                                        return acc;
                                    }, [])
                                    .map((p, i) =>
                                        p === '...' ? (
                                            <span key={`ellipsis-${i}`} className="page-ellipsis">…</span>
                                        ) : (
                                            <button
                                                key={p}
                                                className={`page-num ${page === p ? 'active' : ''}`}
                                                onClick={() => setPage(p)}
                                            >
                                                {p}
                                            </button>
                                        )
                                    )
                                }
                            </div>
                            <button
                                className="page-btn"
                                onClick={() => setPage(p => Math.min(totalPages, p + 1))}
                                disabled={page === totalPages}
                            >
                                Next →
                            </button>
                            <span className="page-info">
                                {(page - 1) * PAGE_SIZE + 1}–{Math.min(page * PAGE_SIZE, orders.length)} of {orders.length}
                            </span>
                        </div>
                    )}
                </>
            )}
        </div>
    );
};

export default OrderHistoryPage;
