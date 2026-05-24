import axiosInstance from '../config/axiosConfig';

/**
 * Supplier Service
 * Handles all supplier-related API calls
 */
const supplierService = {
    getAllSuppliers: async (filters = {}) => {
        const params = new URLSearchParams();
        if (filters.status) params.append('status', filters.status);
        if (filters.name) params.append('name', filters.name);
        const response = await axiosInstance.get(`/suppliers?${params.toString()}`);
        return response.data;
    },

    getSupplierById: async (id) => {
        const response = await axiosInstance.get(`/suppliers/${id}`);
        return response.data;
    },

    createSupplier: async (supplierData) => {
        const response = await axiosInstance.post('/suppliers', supplierData);
        return response.data;
    },

    updateSupplier: async (id, supplierData) => {
        const response = await axiosInstance.put(`/suppliers/${id}`, supplierData);
        return response.data;
    },

    deleteSupplier: async (id) => {
        const response = await axiosInstance.delete(`/suppliers/${id}`);
        return response.data;
    },

    getStatistics: async () => {
        const response = await axiosInstance.get('/suppliers/statistics');
        return response.data;
    },

    updateContractStatus: async (id, status) => {
        const response = await axiosInstance.patch(`/suppliers/${id}/status?status=${status}`);
        return response.data;
    },
};

export default supplierService;
