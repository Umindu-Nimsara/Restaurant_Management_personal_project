import React, { useState, useEffect } from 'react';
import { getAllOrders, updateOrderStatus, cancelOrder } from '../services/orderService';
import OrderCard from '../components/OrderCard';
import SplitOrderModal from '../components/SplitOrderModal';
import './ActiveOrdersPage.css';

const ActiveOrdersPage = () => {
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);
    const [filter, setFilter] = useState('ALL');
    const [autoRefresh, setAutoRefresh] = useState(true);
    const [notification, setNotification] = useState(null);
    const [splitTarget, setSplitTarget] = useState(null);

    // Load orders
    const loadOrders = async () => {
        try {
            const filters = filter === 'ALL' ? {} : { status: filter };
            const result = await getAllOrders(filters);

            // Filter for active statuses only
            const activeOrders = result.data.filter(order =>
                ['PENDING', 'COOKING', 'SERVED'].includes(order.status)
            );

            setOrders(activeOrders);
        } catch (error) {
            console.error('Failed to load orders:', error);
            showNotification('Failed to load orders', 'error');
        } finally {
            setLoading(false);
        }
    };

    // Initial load and auto-refresh
    useEffect(() => {
        loadOrders();

        let interval;
        if (autoRefresh) {
            interval = setInterval(loadOrders, 10000); // Refresh every 10 seconds
        }

        return () => {
            if (interval) clearInterval(interval);
        };
    }, [filter, autoRefresh]);

    // Show notification
    const showNotification = (message, type = 'success') => {
        setNotification({ message, type });
        setTimeout(() => setNotification(null), 3000);
    };

    // Handle status update
    const handleStatusUpdate = async (orderId, newStatus) => {
        try {
            const username = localStorage.getItem('username') || 'chef';
            await updateOrderStatus(orderId, newStatus, username);
            showNotification(`Order status updated to ${newStatus}`, 'success');
            loadOrders();
        } catch (error) {
            console.error('Failed to update status:', error);
            showNotification(error.error || 'Failed to update status', 'error');
        }
    };

    // Handle cancel
    const handleCancel = async (orderId) => {
        try {
            const username = localStorage.getItem('username') || 'staff';
            await cancelOrder(orderId, username);
            showNotification('Order cancelled', 'info');
            loadOrders();
        } catch (error) {
            showNotification(error.error || 'Failed to cancel', 'error');
        }
    };

    // Handle split
    const handleSplit = (order) => setSplitTarget(order);
    const handleSplitSuccess = () => {
        showNotification('Order split successfully! ✂️', 'success');
        setSplitTarget(null);
        loadOrders();
    };

    // Group orders by status
    const groupedOrders = {
        PENDING: orders.filter(o => o.status === 'PENDING'),
        COOKING: orders.filter(o => o.status === 'COOKING'),
        SERVED: orders.filter(o => o.status === 'SERVED')
    };

    if (loading) {
        return (
            <div className="loading-container">
                <div className="spinner-large"></div>
                <p>Loading orders...</p>
            </div>
        );
    }

    return (
        <div className="active-orders-page">
            {/* Notification */}
            {notification && (
                <div className={`notification notification-${notification.type}`}>
                    {notification.message}
                </div>
            )}

            {/* Header */}
            <div className="kds-header">
                <div className="header-left">
                    <h1 className="kds-title">
                        <span className="title-icon">📺</span>
                        Kitchen Display System
                    </h1>
                    <p className="kds-subtitle">Real-time order monitoring</p>
                </div>

                <div className="header-controls">
                    {/* Auto-refresh Toggle */}
                    <button
                        className={`refresh-toggle ${autoRefresh ? 'active' : ''}`}
                        onClick={() => setAutoRefresh(!autoRefresh)}
                        title={autoRefresh ? 'Auto-refresh ON' : 'Auto-refresh OFF'}
                    >
                        <span className="toggle-icon">{autoRefresh ? '🔄' : '⏸️'}</span>
                        {autoRefresh ? 'Live' : 'Paused'}
                    </button>

                    {/* Manual Refresh */}
                    <button
                        className="manual-refresh-btn"
                        onClick={loadOrders}
                        title="Refresh now"
                    >
                        🔃 Refresh
                    </button>

                    {/* Active Count */}
                    <div className="active-count">
                        <span className="count-label">Active Orders</span>
                        <span className="count-value">{orders.length}</span>
                    </div>
                </div>
            </div>

            {/* Status Filter */}
            <div className="status-filter">
                {['ALL', 'PENDING', 'COOKING', 'SERVED'].map(status => (
                    <button
                        key={status}
                        className={`filter-btn ${filter === status ? 'active' : ''}`}
                        onClick={() => setFilter(status)}
                        data-status={status}
                    >
                        {status}
                        <span className="filter-count">
                            ({status === 'ALL' ? orders.length : groupedOrders[status]?.length || 0})
                        </span>
                    </button>
                ))}
            </div>

            {/* KDS Board */}
            {filter === 'ALL' ? (
                <div className="kds-board">
                    {/* Pending Column */}
                    <div className="kds-column" data-status="PENDING">
                        <div className="column-header">
                            <span className="column-icon">⏳</span>
                            <h2 className="column-title">Pending</h2>
                            <span className="column-count">{groupedOrders.PENDING.length}</span>
                        </div>
                        <div className="column-orders">
                            {groupedOrders.PENDING.length === 0 ? (
                                <div className="empty-column">
                                    <span className="empty-icon">✓</span>
                                    <p>No pending orders</p>
                                </div>
                            ) : (
                                groupedOrders.PENDING.map(order => (
                                    <OrderCard
                                        key={order.id}
                                        order={order}
                                        onStatusUpdate={handleStatusUpdate}
                                        onSplit={handleSplit}
                                        onCancel={handleCancel}
                                        showActions={true}
                                    />
                                ))
                            )}
                        </div>
                    </div>

                    {/* Cooking Column */}
                    <div className="kds-column" data-status="COOKING">
                        <div className="column-header">
                            <span className="column-icon">👨‍🍳</span>
                            <h2 className="column-title">Cooking</h2>
                            <span className="column-count">{groupedOrders.COOKING.length}</span>
                        </div>
                        <div className="column-orders">
                            {groupedOrders.COOKING.length === 0 ? (
                                <div className="empty-column">
                                    <span className="empty-icon">✓</span>
                                    <p>No orders cooking</p>
                                </div>
                            ) : (
                                groupedOrders.COOKING.map(order => (
                                    <OrderCard
                                        key={order.id}
                                        order={order}
                                        onStatusUpdate={handleStatusUpdate}
                                        onCancel={handleCancel}
                                        showActions={true}
                                    />
                                ))
                            )}
                        </div>
                    </div>

                    {/* Served Column */}
                    <div className="kds-column" data-status="SERVED">
                        <div className="column-header">
                            <span className="column-icon">🍽️</span>
                            <h2 className="column-title">Served</h2>
                            <span className="column-count">{groupedOrders.SERVED.length}</span>
                        </div>
                        <div className="column-orders">
                            {groupedOrders.SERVED.length === 0 ? (
                                <div className="empty-column">
                                    <span className="empty-icon">✓</span>
                                    <p>No served orders</p>
                                </div>
                            ) : (
                                groupedOrders.SERVED.map(order => (
                                    <OrderCard
                                        key={order.id}
                                        order={order}
                                        onStatusUpdate={handleStatusUpdate}
                                        showActions={true}
                                    />
                                ))
                            )}
                        </div>
                    </div>
                </div>
            ) : (
                // Single column view for filtered status
                <div className="single-column-view">
                    {orders.length === 0 ? (
                        <div className="empty-state">
                            <span className="empty-icon">📋</span>
                            <h3>No {filter.toLowerCase()} orders</h3>
                            <p>Orders will appear here when they match this status</p>
                        </div>
                    ) : (
                        <div className="orders-grid">
                            {orders.map(order => (
                                <OrderCard
                                    key={order.id}
                                    order={order}
                                    onStatusUpdate={handleStatusUpdate}
                                    onSplit={handleSplit}
                                    onCancel={handleCancel}
                                    showActions={true}
                                />
                            ))}
                        </div>
                    )}
                </div>
            )}

            {/* Split Order Modal */}
            {splitTarget && (
                <SplitOrderModal
                    order={splitTarget}
                    onClose={() => setSplitTarget(null)}
                    onSuccess={handleSplitSuccess}
                />
            )}
        </div>
    );
};

export default ActiveOrdersPage;
