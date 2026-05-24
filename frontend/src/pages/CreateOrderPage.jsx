import React, { useState, useEffect } from 'react';
import { createOrder } from '../services/orderService';
import menuService from '../services/menuService';
import './CreateOrderPage.css';

// Category icons for display
const CATEGORY_ICONS = {
    STARTERS: '🥗',
    MAIN_COURSE: '🍝',
    BEVERAGES: '🥤',
    DESSERTS: '🍰',
};

const DEFAULT_ICON = '🍽️';

const CreateOrderPage = () => {
    const [menuItems, setMenuItems] = useState([]);
    const [menuLoading, setMenuLoading] = useState(true);
    const [selectedCategory, setSelectedCategory] = useState('All');
    const [cart, setCart] = useState([]);
    const [tableNumber, setTableNumber] = useState('');
    const [customerName, setCustomerName] = useState('');
    const [notes, setNotes] = useState('');
    const [draggedItem, setDraggedItem] = useState(null);
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [notification, setNotification] = useState(null);

    // Fetch real menu items from API
    useEffect(() => {
        const fetchMenuItems = async () => {
            try {
                setMenuLoading(true);
                const response = await menuService.getAllMenuItems();
                const items = (response.data || [])
                    .filter(item => item.isAvailable)
                    .map(item => ({
                        id: item.id,
                        name: item.name,
                        category: item.category,
                        categoryDisplay: item.categoryDisplayName || item.category,
                        price: item.price,
                        description: item.description,
                        imageUrl: item.imageUrl || '',
                        icon: CATEGORY_ICONS[item.category] || DEFAULT_ICON
                    }));
                setMenuItems(items);
            } catch (error) {
                console.error('Error fetching menu items:', error);
                showNotification('Failed to load menu items', 'error');
            } finally {
                setMenuLoading(false);
            }
        };
        fetchMenuItems();
    }, []);

    // Generate categories dynamically from menu items
    const categories = ['All', ...new Set(menuItems.map(item => item.category))];

    const filteredItems = selectedCategory === 'All'
        ? menuItems
        : menuItems.filter(item => item.category === selectedCategory);

    // Add item to cart
    const addToCart = (menuItem) => {
        const existingItem = cart.find(item => item.menuItemId === menuItem.id);

        if (existingItem) {
            setCart(cart.map(item =>
                item.menuItemId === menuItem.id
                    ? { ...item, quantity: item.quantity + 1 }
                    : item
            ));
        } else {
            setCart([...cart, {
                menuItemId: menuItem.id,
                menuItemName: menuItem.name,
                quantity: 1,
                price: menuItem.price,
                specialInstructions: ''
            }]);
        }

        showNotification(`Added ${menuItem.name} to cart`, 'success');
    };

    // Update cart item quantity
    const updateQuantity = (menuItemId, newQuantity) => {
        if (newQuantity <= 0) {
            removeFromCart(menuItemId);
            return;
        }

        setCart(cart.map(item =>
            item.menuItemId === menuItemId
                ? { ...item, quantity: newQuantity }
                : item
        ));
    };

    // Update special instructions
    const updateInstructions = (menuItemId, instructions) => {
        setCart(cart.map(item =>
            item.menuItemId === menuItemId
                ? { ...item, specialInstructions: instructions }
                : item
        ));
    };

    // Remove item from cart
    const removeFromCart = (menuItemId) => {
        setCart(cart.filter(item => item.menuItemId !== menuItemId));
        showNotification('Item removed from cart', 'info');
    };

    // Calculate total
    const calculateTotal = () => {
        return cart.reduce((total, item) => total + (item.price * item.quantity), 0);
    };

    // Clear cart
    const clearCart = () => {
        if (window.confirm('Clear entire cart?')) {
            setCart([]);
            showNotification('Cart cleared', 'info');
        }
    };

    // Show notification
    const showNotification = (message, type = 'success') => {
        setNotification({ message, type });
        setTimeout(() => setNotification(null), 3000);
    };

    // Submit order
    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!tableNumber) {
            showNotification('Please enter table number', 'error');
            return;
        }

        if (cart.length === 0) {
            showNotification('Cart is empty', 'error');
            return;
        }

        setIsSubmitting(true);

        try {
            const username = localStorage.getItem('username') || 'waiter';

            const orderData = {
                tableNumber: parseInt(tableNumber),
                waiterUsername: username,
                customerName: customerName || undefined,
                items: cart,
                notes: notes || undefined
            };

            const result = await createOrder(orderData);

            showNotification(`Order #${result.data.id.slice(-6)} created successfully!`, 'success');

            // Reset form
            setCart([]);
            setTableNumber('');
            setCustomerName('');
            setNotes('');

        } catch (error) {
            console.error('Order creation failed:', error);
            showNotification(error.error || 'Failed to create order', 'error');
        } finally {
            setIsSubmitting(false);
        }
    };

    // Drag and drop handlers
    const handleDragStart = (e, item) => {
        setDraggedItem(item);
        e.dataTransfer.effectAllowed = 'copy';
    };

    const handleDragOver = (e) => {
        e.preventDefault();
        e.dataTransfer.dropEffect = 'copy';
    };

    const handleDrop = (e) => {
        e.preventDefault();
        if (draggedItem) {
            addToCart(draggedItem);
            setDraggedItem(null);
        }
    };

    return (
        <div className="create-order-page">
            {/* Notification */}
            {notification && (
                <div className={`notification notification-${notification.type}`}>
                    {notification.message}
                </div>
            )}

            <div className="page-header">
                <h1 className="page-title">
                    <span className="title-icon">🍽️</span>
                    Create New Order
                </h1>
                <p className="page-subtitle">Select items from the menu and add to cart</p>
            </div>

            <div className="order-content">
                {/* Menu Section */}
                <div className="menu-section">
                    {/* Category Filter */}
                    <div className="category-filter">
                        {categories.map(category => (
                            <button
                                key={category}
                                className={`category-btn ${selectedCategory === category ? 'active' : ''}`}
                                onClick={() => setSelectedCategory(category)}
                            >
                                {category === 'All' ? 'All' : (CATEGORY_ICONS[category] || '🍽️')} {category === 'All' ? '' : (category.replace(/_/g, ' '))}
                                {category === 'All' && ' Categories'}
                            </button>
                        ))}
                    </div>

                    {/* Menu Items Grid */}
                    <div className="menu-grid">
                        {menuLoading ? (
                            <div className="menu-loading">
                                <span className="spinner"></span>
                                <p>Loading menu items...</p>
                            </div>
                        ) : filteredItems.length === 0 ? (
                            <div className="menu-loading">
                                <span>🍽️</span>
                                <p>No menu items available</p>
                            </div>
                        ) : (
                            filteredItems.map(item => (
                                <div
                                    key={item.id}
                                    className="menu-item"
                                    draggable
                                    onDragStart={(e) => handleDragStart(e, item)}
                                    onClick={() => addToCart(item)}
                                >
                                    {item.imageUrl ? (
                                        <div className="menu-item-image">
                                            <img
                                                src={item.imageUrl}
                                                alt={item.name}
                                                onError={(e) => {
                                                    e.target.style.display = 'none';
                                                    e.target.nextSibling.style.display = 'flex';
                                                }}
                                            />
                                            <div className="menu-item-icon-fallback" style={{ display: 'none' }}>{item.icon}</div>
                                        </div>
                                    ) : (
                                        <div className="menu-item-icon">{item.icon}</div>
                                    )}
                                    <h3 className="menu-item-name">{item.name}</h3>
                                    <p className="menu-item-category">{item.categoryDisplay || item.category}</p>
                                    <div className="menu-item-footer">
                                        <span className="menu-item-price">${item.price.toFixed(2)}</span>
                                        <button className="add-btn" title="Add to cart">+</button>
                                    </div>
                                </div>
                            ))
                        )}
                    </div>
                </div>

                {/* Cart Section */}
                <div
                    className="cart-section"
                    onDragOver={handleDragOver}
                    onDrop={handleDrop}
                >
                    <div className="cart-header">
                        <h2 className="cart-title">
                            <span className="cart-icon">🛒</span>
                            Cart ({cart.length})
                        </h2>
                        {cart.length > 0 && (
                            <button className="clear-cart-btn" onClick={clearCart}>
                                Clear All
                            </button>
                        )}
                    </div>

                    {/* Order Details Form */}
                    <form onSubmit={handleSubmit} className="order-form">
                        <div className="form-group">
                            <label htmlFor="tableNumber">Table Number *</label>
                            <input
                                id="tableNumber"
                                type="number"
                                min="1"
                                value={tableNumber}
                                onChange={(e) => setTableNumber(e.target.value)}
                                placeholder="e.g., 5"
                                required
                            />
                        </div>

                        <div className="form-group">
                            <label htmlFor="customerName">Customer Name</label>
                            <input
                                id="customerName"
                                type="text"
                                value={customerName}
                                onChange={(e) => setCustomerName(e.target.value)}
                                placeholder="Optional"
                            />
                        </div>

                        {/* Cart Items */}
                        <div className="cart-items">
                            {cart.length === 0 ? (
                                <div className="empty-cart">
                                    <span className="empty-icon">🛒</span>
                                    <p>Drag & drop items here or click to add</p>
                                </div>
                            ) : (
                                cart.map(item => (
                                    <div key={item.menuItemId} className="cart-item">
                                        <div className="cart-item-header">
                                            <h4 className="cart-item-name">{item.menuItemName}</h4>
                                            <button
                                                type="button"
                                                className="remove-item-btn"
                                                onClick={() => removeFromCart(item.menuItemId)}
                                                title="Remove item"
                                            >
                                                ✖
                                            </button>
                                        </div>

                                        <div className="cart-item-controls">
                                            <div className="quantity-control">
                                                <button
                                                    type="button"
                                                    onClick={() => updateQuantity(item.menuItemId, item.quantity - 1)}
                                                >
                                                    −
                                                </button>
                                                <span className="quantity">{item.quantity}</span>
                                                <button
                                                    type="button"
                                                    onClick={() => updateQuantity(item.menuItemId, item.quantity + 1)}
                                                >
                                                    +
                                                </button>
                                            </div>
                                            <span className="cart-item-price">
                                                ${(item.price * item.quantity).toFixed(2)}
                                            </span>
                                        </div>

                                        <textarea
                                            className="special-instructions"
                                            placeholder="Special instructions (e.g., no onions, extra spicy)"
                                            value={item.specialInstructions}
                                            onChange={(e) => updateInstructions(item.menuItemId, e.target.value)}
                                            rows="2"
                                        />
                                    </div>
                                ))
                            )}
                        </div>

                        {/* Notes */}
                        <div className="form-group">
                            <label htmlFor="notes">Order Notes</label>
                            <textarea
                                id="notes"
                                value={notes}
                                onChange={(e) => setNotes(e.target.value)}
                                placeholder="Any additional notes for this order..."
                                rows="3"
                            />
                        </div>

                        {/* Total */}
                        <div className="cart-total">
                            <span className="total-label">Total</span>
                            <span className="total-amount">${calculateTotal().toFixed(2)}</span>
                        </div>

                        {/* Submit Button */}
                        <button
                            type="submit"
                            className="submit-order-btn"
                            disabled={isSubmitting || cart.length === 0}
                        >
                            {isSubmitting ? (
                                <>
                                    <span className="spinner"></span>
                                    Creating Order...
                                </>
                            ) : (
                                <>
                                    <span className="btn-icon">✓</span>
                                    Create Order
                                </>
                            )}
                        </button>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default CreateOrderPage;
