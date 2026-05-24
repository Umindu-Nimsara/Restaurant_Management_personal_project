import axiosInstance from '../config/axiosConfig';

/**
 * User Service
 * Handles all user management API calls
 */
const userService = {
    getAllUsers: async () => {
        const response = await axiosInstance.get('/auth/users');
        return response.data;
    },

    getCurrentUser: async () => {
        const response = await axiosInstance.get('/auth/me');
        return response.data;
    },

    updateUserRole: async (userId, role) => {
        const response = await axiosInstance.patch(`/auth/users/${userId}/role`, { role });
        return response.data;
    },

    deleteUser: async (userId) => {
        const response = await axiosInstance.delete(`/auth/users/${userId}`);
        return response.data;
    },
};

export default userService;
