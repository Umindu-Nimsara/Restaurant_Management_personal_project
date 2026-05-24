import axiosInstance from '../config/axiosConfig';

/**
 * Menu Service
 * 
 * API service for menu item operations.
 * All requests automatically include JWT token via axios interceptor.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */

const menuService = {
    /**
     * Get all menu items with optional filters
     * 
     * @param {Object} filters - { category, available, search }
     * @returns {Promise} Menu items array
     */
    getAllMenuItems: async (filters = {}) => {
        const params = new URLSearchParams();
        if (filters.category) params.append('category', filters.category);
        if (filters.available !== undefined) params.append('available', filters.available);
        if (filters.search) params.append('search', filters.search);

        const response = await axiosInstance.get(`/menu?${params.toString()}`);
        return response.data;
    },

    /**
     * Get available menu items only
     * 
     * @returns {Promise} Available menu items
     */
    getAvailableMenuItems: async () => {
        const response = await axiosInstance.get('/menu/available');
        return response.data;
    },

    /**
     * Get menu item by ID
     * 
     * @param {string} id - Menu item ID
     * @returns {Promise} Menu item details
     */
    getMenuItemById: async (id) => {
        const response = await axiosInstance.get(`/menu/${id}`);
        return response.data;
    },

    /**
     * Get menu items by category
     * 
     * @param {string} category - Category name
     * @returns {Promise} Menu items in category
     */
    getMenuItemsByCategory: async (category) => {
        const response = await axiosInstance.get(`/menu/category/${category}`);
        return response.data;
    },

    /**
     * Create new menu item
     * 
     * @param {Object} menuItem - Menu item data
     * @returns {Promise} Created menu item
     */
    createMenuItem: async (menuItem) => {
        const response = await axiosInstance.post('/menu', menuItem);
        return response.data;
    },

    /**
     * Update menu item
     * 
     * @param {string} id - Menu item ID
     * @param {Object} menuItem - Updated data
     * @returns {Promise} Updated menu item
     */
    updateMenuItem: async (id, menuItem) => {
        const response = await axiosInstance.put(`/menu/${id}`, menuItem);
        return response.data;
    },

    /**
     * Delete menu item
     * 
     * @param {string} id - Menu item ID
     * @returns {Promise} Success message
     */
    deleteMenuItem: async (id) => {
        const response = await axiosInstance.delete(`/menu/${id}`);
        return response.data;
    },

    /**
     * Toggle menu item availability
     * 
     * @param {string} id - Menu item ID
     * @returns {Promise} Updated menu item
     */
    toggleAvailability: async (id) => {
        const response = await axiosInstance.patch(`/menu/${id}/availability/toggle`);
        return response.data;
    },

    /**
     * Update menu item availability
     * 
     * @param {string} id - Menu item ID
     * @param {boolean} isAvailable - Availability status
     * @returns {Promise} Updated menu item
     */
    updateAvailability: async (id, isAvailable) => {
        const response = await axiosInstance.patch(`/menu/${id}/availability`, { isAvailable });
        return response.data;
    },

    /**
     * Get price history for menu item
     * 
     * @param {string} id - Menu item ID
     * @returns {Promise} Price history array
     */
    getPriceHistory: async (id) => {
        const response = await axiosInstance.get(`/menu/${id}/price-history`);
        return response.data;
    },

    /**
     * Get menu statistics
     * 
     * @returns {Promise} Menu statistics
     */
    getStatistics: async () => {
        const response = await axiosInstance.get('/menu/statistics');
        return response.data;
    },

    /**
     * Search menu items
     * 
     * @param {string} query - Search term
     * @returns {Promise} Matching menu items
     */
    searchMenuItems: async (query) => {
        const response = await axiosInstance.get(`/menu/search?query=${encodeURIComponent(query)}`);
        return response.data;
    }
};

export default menuService;
