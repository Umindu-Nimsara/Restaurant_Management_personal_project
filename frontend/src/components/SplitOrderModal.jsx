import React, { useState } from 'react';
import { splitOrderEqual, splitOrderCustom, formatCurrency } from '../services/orderService';
import './SplitOrderModal.css';

const SplitOrderModal = ({ order, onClose, onSuccess }) => {
    const [splitMode, setSplitMode] = useState('equal'); // 'equal' or 'custom'
    const [splitCount, setSplitCount] = useState(2);
    const [reason, setReason] = useState('');
    const [itemGroups, setItemGroups] = useState([[], []]);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [error, setError] = useState(null);

    // Initialize item groups when switching to custom mode
    const handleChangeSplitMode = (mode) => {
        setSplitMode(mode);
        if (mode === 'custom' && itemGroups.every(group => group.length === 0)) {
            // Auto-distribute items evenly as starting point
            const groups = Array.from({ length: splitCount }, () => []);
            order.items.forEach((item, index) => {
                groups[index % splitCount].push({ ...item });
            });
            setItemGroups(groups);
        }
    };

    // Update split count
    const handleSplitCountChange = (count) => {
        const newCount = Math.max(2, Math.min(10, count));
        setSplitCount(newCount);

        if (splitMode === 'custom') {
            // Adjust item groups
            const newGroups = Array.from({ length: newCount }, (_, i) => itemGroups[i] || []);
            setItemGroups(newGroups);
        }
    };

    // Move item between groups (custom mode)
    const moveItem = (item, fromGroupIndex, toGroupIndex) => {
        if (fromGroupIndex === null) {
            // Add item to group
            const newGroups = [...itemGroups];
            newGroups[toGroupIndex] = [...newGroups[toGroupIndex], { ...item, quantity: 1 }];
            setItemGroups(newGroups);
        } else {
            // Move item between groups
            const newGroups = [...itemGroups];
            const itemToMove = newGroups[fromGroupIndex].find(i => i.menuItemId === item.menuItemId);

            if (itemToMove) {
                newGroups[fromGroupIndex] = newGroups[fromGroupIndex].filter(i => i.menuItemId !== item.menuItemId);
                newGroups[toGroupIndex] = [...newGroups[toGroupIndex], { ...itemToMove }];
                setItemGroups(newGroups);
            }
        }
    };

    // Update item quantity in group
    const updateItemQuantity = (groupIndex, menuItemId, newQuantity) => {
        const newGroups = [...itemGroups];
        const item = newGroups[groupIndex].find(i => i.menuItemId === menuItemId);

        if (item) {
            if (newQuantity <= 0) {
                newGroups[groupIndex] = newGroups[groupIndex].filter(i => i.menuItemId !== menuItemId);
            } else {
                item.quantity = newQuantity;
            }
            setItemGroups(newGroups);
        }
    };

    // Calculate group total
    const getGroupTotal = (group) => {
        return group.reduce((total, item) => total + (item.price * item.quantity), 0);
    };

    // Validate custom split
    const validateCustomSplit = () => {
        // Check if all groups have at least one item
        if (itemGroups.some(group => group.length === 0)) {
            setError('Each bill must have at least one item');
            return false;
        }

        // Check if item quantities don't exceed original
        const itemTotals = {};
        itemGroups.forEach(group => {
            group.forEach(item => {
                itemTotals[item.menuItemId] = (itemTotals[item.menuItemId] || 0) + item.quantity;
            });
        });

        for (const [menuItemId, total] of Object.entries(itemTotals)) {
            const originalItem = order.items.find(i => i.menuItemId === menuItemId);
            if (total > originalItem.quantity) {
                setError(`Too many ${originalItem.menuItemName} items assigned`);
                return false;
            }
        }

        return true;
    };

    // Handle submit
    const handleSubmit = async (e) => {
        e.preventDefault();
        setError(null);
        setIsSubmitting(true);

        try {
            const username = localStorage.getItem('username') || 'waiter';
            let result;

            if (splitMode === 'equal') {
                result = await splitOrderEqual(order.id, splitCount, username, reason);
            } else {
                if (!validateCustomSplit()) {
                    setIsSubmitting(false);
                    return;
                }
                result = await splitOrderCustom(order.id, itemGroups, username, reason);
            }

            onSuccess && onSuccess(result);
            onClose();
        } catch (error) {
            console.error('Split failed:', error);
            setError(error.error || 'Failed to split order');
            setIsSubmitting(false);
        }
    };

    return (
        <div className="modal-overlay" onClick={onClose}>
            <div className="split-modal" onClick={(e) => e.stopPropagation()}>
                {/* Header */}
                <div className="modal-header">
                    <h2 className="modal-title">
                        <span className="modal-icon">✂️</span>
                        Split Order #{order.id?.slice(-6)}
                    </h2>
                    <button className="modal-close" onClick={onClose}>✖</button>
                </div>

                {/* Original Order Info */}
                <div className="original-order-info">
                    <div className="info-row">
                        <span className="info-label">Table:</span>
                        <span className="info-value">{order.tableNumber}</span>
                    </div>
                    <div className="info-row">
                        <span className="info-label">Total:</span>
                        <span className="info-value">{formatCurrency(order.totalAmount)}</span>
                    </div>
                    <div className="info-row">
                        <span className="info-label">Items:</span>
                        <span className="info-value">{order.items?.length}</span>
                    </div>
                </div>

                {/* Error */}
                {error && (
                    <div className="error-message">
                        <span className="error-icon">⚠️</span>
                        {error}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="split-form">
                    {/* Split Mode Selector */}
                    <div className="mode-selector">
                        <button
                            type="button"
                            className={`mode-btn ${splitMode === 'equal' ? 'active' : ''}`}
                            onClick={() => handleChangeSplitMode('equal')}
                        >
                            <span className="mode-icon">⚖️</span>
                            <div className="mode-info">
                                <h4>Equal Split</h4>
                                <p>Divide total amount equally</p>
                            </div>
                        </button>
                        <button
                            type="button"
                            className={`mode-btn ${splitMode === 'custom' ? 'active' : ''}`}
                            onClick={() => handleChangeSplitMode('custom')}
                        >
                            <span className="mode-icon">🔧</span>
                            <div className="mode-info">
                                <h4>Custom Split</h4>
                                <p>Assign specific items to each bill</p>
                            </div>
                        </button>
                    </div>

                    {/* Split Count */}
                    <div className="form-group">
                        <label htmlFor="splitCount">Number of Bills</label>
                        <div className="count-control">
                            <button
                                type="button"
                                onClick={() => handleSplitCountChange(splitCount - 1)}
                                disabled={splitCount <= 2}
                            >
                                −
                            </button>
                            <input
                                id="splitCount"
                                type="number"
                                min="2"
                                max="10"
                                value={splitCount}
                                onChange={(e) => handleSplitCountChange(parseInt(e.target.value) || 2)}
                            />
                            <button
                                type="button"
                                onClick={() => handleSplitCountChange(splitCount + 1)}
                                disabled={splitCount >= 10}
                            >
                                +
                            </button>
                        </div>
                    </div>

                    {/* Equal Split Preview */}
                    {splitMode === 'equal' && (
                        <div className="split-preview">
                            <h3 className="preview-title">Split Preview</h3>
                            <div className="preview-bills">
                                {Array.from({ length: splitCount }).map((_, index) => (
                                    <div key={index} className="preview-bill">
                                        <span className="bill-label">Bill {index + 1}</span>
                                        <span className="bill-amount">
                                            {formatCurrency(order.totalAmount / splitCount)}
                                        </span>
                                    </div>
                                ))}
                            </div>
                        </div>
                    )}

                    {/* Custom Split Interface */}
                    {splitMode === 'custom' && (
                        <div className="custom-split-interface">
                            <h3 className="interface-title">Assign Items to Bills</h3>

                            <div className="custom-groups">
                                {itemGroups.map((group, groupIndex) => (
                                    <div key={groupIndex} className="custom-group">
                                        <div className="group-header">
                                            <h4>Bill {groupIndex + 1}</h4>
                                            <span className="group-total">
                                                {formatCurrency(getGroupTotal(group))}
                                            </span>
                                        </div>

                                        <div className="group-items">
                                            {group.length === 0 ? (
                                                <div className="empty-group">Drop items here</div>
                                            ) : (
                                                group.map(item => (
                                                    <div key={item.menuItemId} className="group-item">
                                                        <div className="item-name">{item.menuItemName}</div>
                                                        <div className="item-controls">
                                                            <button
                                                                type="button"
                                                                onClick={() => updateItemQuantity(groupIndex, item.menuItemId, item.quantity - 1)}
                                                            >
                                                                −
                                                            </button>
                                                            <span>{item.quantity}</span>
                                                            <button
                                                                type="button"
                                                                onClick={() => updateItemQuantity(groupIndex, item.menuItemId, item.quantity + 1)}
                                                            >
                                                                +
                                                            </button>
                                                        </div>
                                                        <span className="item-price">
                                                            {formatCurrency(item.price * item.quantity)}
                                                        </span>
                                                    </div>
                                                ))
                                            )}
                                        </div>
                                    </div>
                                ))}
                            </div>

                            {/* Available Items */}
                            <div className="available-items">
                                <h4>Available Items (Drag to bills)</h4>
                                <div className="items-list">
                                    {order.items?.map(item => (
                                        <div key={item.menuItemId} className="available-item">
                                            <span>{item.menuItemName}</span>
                                            <span className="available-quantity">× {item.quantity}</span>
                                            <div className="add-to-bills">
                                                {itemGroups.map((_, groupIndex) => (
                                                    <button
                                                        key={groupIndex}
                                                        type="button"
                                                        onClick={() => moveItem(item, null, groupIndex)}
                                                        title={`Add to Bill ${groupIndex + 1}`}
                                                    >
                                                        → {groupIndex + 1}
                                                    </button>
                                                ))}
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            </div>
                        </div>
                    )}

                    {/* Reason */}
                    <div className="form-group">
                        <label htmlFor="reason">Reason (Optional)</label>
                        <textarea
                            id="reason"
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                            placeholder="e.g., Customer request to split bill"
                            rows="2"
                        />
                    </div>

                    {/* Actions */}
                    <div className="modal-actions">
                        <button
                            type="button"
                            className="btn btn-cancel"
                            onClick={onClose}
                            disabled={isSubmitting}
                        >
                            Cancel
                        </button>
                        <button
                            type="submit"
                            className="btn btn-submit"
                            disabled={isSubmitting}
                        >
                            {isSubmitting ? (
                                <>
                                    <span className="spinner"></span>
                                    Splitting...
                                </>
                            ) : (
                                <>
                                    <span className="btn-icon">✂️</span>
                                    Split Order
                                </>
                            )}
                        </button>
                    </div>
                </form>
            </div>
        </div>
    );
};

export default SplitOrderModal;
