import React from 'react';
import {
    getStatusColor,
    getStatusDisplay,
    formatCurrency,
    formatDateTime,
    getNextStatus
} from '../services/orderService';
import './OrderCard.css';

const OrderCard = ({ order, onStatusUpdate, onSplit, onCancel, showActions = true }) => {
    const handleStatusUpdate = async () => {
        const nextStatus = getNextStatus(order.status);
        if (nextStatus && onStatusUpdate) {
            await onStatusUpdate(order.id, nextStatus);
        }
    };

    const handleCancel = () => {
        if (onCancel && window.confirm('Are you sure you want to cancel this order?')) {
            onCancel(order.id);
        }
    };

    const handleSplit = () => {
        if (onSplit) {
            onSplit(order);
        }
    };

    const canAdvance = getNextStatus(order.status) !== null;
    const canCancel = order.status === 'PENDING' || order.status === 'COOKING';
    const canSplit = order.status === 'PENDING';

    return (
        <div className="order-card" data-status={order.status}>
            {/* Header */}
            <div className="order-card-header">
                <div className="order-info">
                    <h3 className="order-id">Order #{order.id?.slice(-6)}</h3>
                    <span className="table-number">Table {order.tableNumber}</span>
                </div>
                <span
                    className="status-badge"
                    style={{ backgroundColor: getStatusColor(order.status) }}
                >
                    {getStatusDisplay(order.status)}
                </span>
            </div>

            {/* Customer & Waiter Info */}
            <div className="order-meta">
                {order.customerName && (
                    <div className="meta-item">
                        <span className="meta-icon">👤</span>
                        <span className="meta-label">Customer:</span>
                        <span className="meta-value">{order.customerName}</span>
                    </div>
                )}
                <div className="meta-item">
                    <span className="meta-icon">👔</span>
                    <span className="meta-label">Waiter:</span>
                    <span className="meta-value">{order.waiterUsername}</span>
                </div>
                <div className="meta-item">
                    <span className="meta-icon">🕒</span>
                    <span className="meta-label">Time:</span>
                    <span className="meta-value">{formatDateTime(order.createdAt)}</span>
                </div>
            </div>

            {/* Order Items */}
            <div className="order-items">
                <h4 className="items-title">Items</h4>
                <ul className="items-list">
                    {order.items?.map((item, index) => (
                        <li key={index} className="order-item">
                            <div className="item-details">
                                <span className="item-quantity">{item.quantity}x</span>
                                <div className="item-info">
                                    <span className="item-name">{item.menuItemName}</span>
                                    {item.specialInstructions && (
                                        <span className="item-instructions">
                                            📝 {item.specialInstructions}
                                        </span>
                                    )}
                                </div>
                            </div>
                            <span className="item-price">{formatCurrency(item.subtotal)}</span>
                        </li>
                    ))}
                </ul>
            </div>

            {/* Notes */}
            {order.notes && (
                <div className="order-notes">
                    <span className="notes-icon">💬</span>
                    <p className="notes-text">{order.notes}</p>
                </div>
            )}

            {/* Total */}
            <div className="order-total">
                <span className="total-label">Total</span>
                <span className="total-amount">{formatCurrency(order.totalAmount)}</span>
            </div>

            {/* Action Buttons */}
            {showActions && (
                <div className="order-actions">
                    {canAdvance && (
                        <button
                            className="btn btn-advance"
                            onClick={handleStatusUpdate}
                            style={{
                                background: `linear-gradient(135deg, ${getStatusColor(getNextStatus(order.status))} 0%, ${getStatusColor(getNextStatus(order.status))}dd 100%)`
                            }}
                        >
                            <span className="btn-icon">→</span>
                            {getStatusDisplay(getNextStatus(order.status))}
                        </button>
                    )}

                    {canSplit && (
                        <button
                            className="btn btn-split"
                            onClick={handleSplit}
                            title="Split order into multiple bills"
                        >
                            <span className="btn-icon">✂️</span>
                            Split
                        </button>
                    )}

                    {canCancel && (
                        <button
                            className="btn btn-cancel"
                            onClick={handleCancel}
                            title="Cancel this order"
                        >
                            <span className="btn-icon">✖</span>
                            Cancel
                        </button>
                    )}
                </div>
            )}
        </div>
    );
};

export default OrderCard;
