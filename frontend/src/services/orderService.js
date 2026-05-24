import axios from 'axios';

const API_URL = 'http://localhost:8080/api';

// Helper to get auth headers
const getAuthHeader = () => {
    const token = localStorage.getItem('token');
    return {
        headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
        }
    };
};

// ==================== ORDER CRUD ====================

/**
 * Create a new order
 */
export const createOrder = async (orderData) => {
    try {
        const response = await axios.post(`${API_URL}/orders`, orderData, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Get all orders with optional filters
 */
export const getAllOrders = async (filters = {}) => {
    try {
        const params = new URLSearchParams();
        Object.keys(filters).forEach(key => {
            if (filters[key]) params.append(key, filters[key]);
        });

        const response = await axios.get(
            `${API_URL}/orders?${params.toString()}`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Get order by ID
 */
export const getOrderById = async (orderId) => {
    try {
        const response = await axios.get(`${API_URL}/orders/${orderId}`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Update order details (PENDING only)
 */
export const updateOrder = async (orderId, orderData) => {
    try {
        const response = await axios.put(
            `${API_URL}/orders/${orderId}`,
            orderData,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Update order status
 */
export const updateOrderStatus = async (orderId, status, changedBy) => {
    try {
        const response = await axios.patch(
            `${API_URL}/orders/${orderId}/status`,
            { status, changedBy },
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Cancel order
 */
export const cancelOrder = async (orderId, cancelledBy) => {
    try {
        const params = cancelledBy ? `?cancelledBy=${cancelledBy}` : '';
        const response = await axios.delete(
            `${API_URL}/orders/${orderId}${params}`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

// ==================== ADVANCED FEATURES ====================

/**
 * Get active orders for a table
 */
export const getActiveOrdersByTable = async (tableNumber) => {
    try {
        const response = await axios.get(
            `${API_URL}/orders/table/${tableNumber}/active`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Get order statistics
 */
export const getOrderStatistics = async () => {
    try {
        const response = await axios.get(`${API_URL}/orders/statistics`, getAuthHeader());
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Split order - Equal split
 */
export const splitOrderEqual = async (orderId, splitCount, requestedBy, reason = '') => {
    try {
        const response = await axios.post(
            `${API_URL}/orders/${orderId}/split`,
            {
                splitCount,
                requestedBy,
                reason
            },
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Split order - Custom split with item groups
 */
export const splitOrderCustom = async (orderId, itemGroups, requestedBy, reason = '') => {
    try {
        const response = await axios.post(
            `${API_URL}/orders/${orderId}/split`,
            {
                itemGroups,
                requestedBy,
                reason
            },
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

/**
 * Get order analytics
 */
export const getOrderAnalytics = async (
    period = 'daily',
    date = null,
    startDate = null,
    endDate = null
) => {
    try {
        const params = new URLSearchParams({ period });
        if (date) params.append('date', date);
        if (startDate) params.append('startDate', startDate);
        if (endDate) params.append('endDate', endDate);

        const response = await axios.get(
            `${API_URL}/orders/analytics?${params.toString()}`,
            getAuthHeader()
        );
        return response.data;
    } catch (error) {
        throw error.response?.data || error.message;
    }
};

// ==================== HELPER FUNCTIONS ====================

/**
 * Get status badge color
 */
export const getStatusColor = (status) => {
    const colors = {
        PENDING: '#ff9800',
        COOKING: '#2196f3',
        SERVED: '#4caf50',
        PAID: '#9c27b0',
        CANCELLED: '#f44336'
    };
    return colors[status] || '#757575';
};

/**
 * Get status display name
 */
export const getStatusDisplay = (status) => {
    const displays = {
        PENDING: 'Pending',
        COOKING: 'Cooking',
        SERVED: 'Served',
        PAID: 'Paid',
        CANCELLED: 'Cancelled'
    };
    return displays[status] || status;
};

/**
 * Format currency
 */
export const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
    }).format(amount);
};

/**
 * Format date/time
 */
export const formatDateTime = (dateString) => {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit'
    }).format(date);
};

/**
 * Get next status
 */
export const getNextStatus = (currentStatus) => {
    const transitions = {
        PENDING: 'COOKING',
        COOKING: 'SERVED',
        SERVED: 'PAID'
    };
    return transitions[currentStatus] || null;
};

export default {
    createOrder,
    getAllOrders,
    getOrderById,
    updateOrder,
    updateOrderStatus,
    cancelOrder,
    getActiveOrdersByTable,
    getOrderStatistics,
    splitOrderEqual,
    splitOrderCustom,
    getOrderAnalytics,
    getStatusColor,
    getStatusDisplay,
    formatCurrency,
    formatDateTime,
    getNextStatus
};
