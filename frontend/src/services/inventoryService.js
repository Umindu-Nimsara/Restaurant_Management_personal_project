import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api/inventory';

// Get auth token from localStorage
const getAuthHeader = () => {
    const token = localStorage.getItem('token');
    return token ? { Authorization: `Bearer ${token}` } : {};
};

const inventoryService = {
    // Get all ingredients
    getAllIngredients: async () => {
        const response = await axios.get(API_BASE_URL, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get ingredient by ID
    getIngredientById: async (id) => {
        const response = await axios.get(`${API_BASE_URL}/${id}`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get low-stock items
    getLowStockItems: async () => {
        const response = await axios.get(`${API_BASE_URL}/low-stock`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get expiring items
    getExpiringItems: async (days = 7) => {
        const response = await axios.get(`${API_BASE_URL}/expiring?days=${days}`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get expired items
    getExpiredItems: async () => {
        const response = await axios.get(`${API_BASE_URL}/expired`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get critical items
    getCriticalItems: async (days = 7) => {
        const response = await axios.get(`${API_BASE_URL}/critical?days=${days}`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Search ingredients
    searchIngredients: async (query) => {
        const response = await axios.get(`${API_BASE_URL}/search?query=${query}`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get by category
    getByCategory: async (category) => {
        const response = await axios.get(`${API_BASE_URL}/category/${category}`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get statistics
    getStatistics: async () => {
        const response = await axios.get(`${API_BASE_URL}/statistics`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Create ingredient
    createIngredient: async (ingredient) => {
        const response = await axios.post(API_BASE_URL, ingredient, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Update ingredient
    updateIngredient: async (id, ingredient) => {
        const response = await axios.put(`${API_BASE_URL}/${id}`, ingredient, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Delete ingredient
    deleteIngredient: async (id) => {
        const response = await axios.delete(`${API_BASE_URL}/${id}`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Adjust stock
    adjustStock: async (id, adjustment) => {
        const response = await axios.patch(
            `${API_BASE_URL}/${id}/adjust-stock`,
            adjustment,
            {
                headers: getAuthHeader(),
            }
        );
        return response.data;
    },

    // Get stock history
    getStockHistory: async (id) => {
        const response = await axios.get(`${API_BASE_URL}/${id}/stock-history`, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Record waste
    recordWaste: async (wasteData) => {
        const response = await axios.post(`${API_BASE_URL}/waste`, wasteData, {
            headers: getAuthHeader(),
        });
        return response.data;
    },

    // Get monthly report
    getMonthlyReport: async (month, year) => {
        const response = await axios.get(
            `${API_BASE_URL}/reports/monthly?month=${month}&year=${year}`,
            {
                headers: getAuthHeader(),
            }
        );
        return response.data;
    },
};

export default inventoryService;
