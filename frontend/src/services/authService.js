import axiosInstance from '../config/axiosConfig';
import { jwtDecode } from 'jwt-decode';

/**
 * Authentication Service
 * Handles all authentication-related API calls
 */
const authService = {
    /**
     * Login user
     * @param {Object} credentials - {username, password}
     * @returns {Promise} - User data and token
     */
    login: async (credentials) => {
        try {
            const response = await axiosInstance.post('/auth/login', credentials);

            // Backend returns: { success, message, data: { token, type, id, username, email, fullName, role, ... } }
            const authData = response.data.data || response.data;
            const token = authData.token;
            const user = {
                id: authData.id,
                username: authData.username,
                email: authData.email,
                fullName: authData.fullName,
                role: authData.role,
            };

            // Store token and user in localStorage
            if (token) {
                localStorage.setItem('token', token);
            }
            localStorage.setItem('user', JSON.stringify(user));

            return { token, user };
        } catch (error) {
            throw error.response?.data || { message: 'Login failed' };
        }
    },

    /**
     * Register new user
     * @param {Object} userData - {username, email, password, fullName, role}
     * @returns {Promise} - Created user data
     */
    register: async (userData) => {
        try {
            const response = await axiosInstance.post('/auth/register', userData);
            return response.data;
        } catch (error) {
            throw error.response?.data || { message: 'Registration failed' };
        }
    },

    /**
     * Logout user
     * Clears localStorage and redirects to login
     */
    logout: () => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
        // Only redirect if we are not already on the login page
        if (window.location.pathname !== '/login') {
            window.location.href = '/login';
        }
    },

    /**
     * Get current user from localStorage
     * @returns {Object|null} - User object or null
     */
    getCurrentUser: () => {
        try {
            const userStr = localStorage.getItem('user');
            return userStr ? JSON.parse(userStr) : null;
        } catch {
            return null;
        }
    },

    /**
     * Get JWT token from localStorage
     * @returns {string|null} - JWT token or null
     */
    getToken: () => {
        return localStorage.getItem('token');
    },

    /**
     * Check if user is authenticated
     * @returns {boolean} - True if authenticated, false otherwise
     */
    isAuthenticated: () => {
        const token = authService.getToken();

        if (!token) {
            return false;
        }

        try {
            // Decode token to check expiration
            const decoded = jwtDecode(token);
            const currentTime = Date.now() / 1000;

            if (decoded.exp < currentTime) {
                // Token expired — clear storage but DON'T redirect (avoid loop)
                localStorage.removeItem('token');
                localStorage.removeItem('user');
                return false;
            }

            return true;
        } catch (error) {
            // Invalid token — clear storage but DON'T redirect
            localStorage.removeItem('token');
            localStorage.removeItem('user');
            return false;
        }
    },

    /**
     * Check if user has specific role
     * @param {string} requiredRole - Role to check (ADMIN, CHEF, WAITER)
     * @returns {boolean} - True if user has role, false otherwise
     */
    hasRole: (requiredRole) => {
        const user = authService.getCurrentUser();

        if (!user || !user.role) {
            return false;
        }

        // ADMIN has access to everything
        if (user.role === 'ADMIN') {
            return true;
        }

        return user.role === requiredRole;
    },

    /**
     * Check if user has any of the specified roles
     * @param {Array<string>} roles - Array of roles to check
     * @returns {boolean} - True if user has any of the roles
     */
    hasAnyRole: (roles) => {
        const user = authService.getCurrentUser();

        if (!user || !user.role) {
            return false;
        }

        // ADMIN has access to everything
        if (user.role === 'ADMIN') {
            return true;
        }

        return roles.includes(user.role);
    },

    /**
     * Refresh token (if implemented on backend)
     * @returns {Promise} - New token
     */
    refreshToken: async () => {
        try {
            const response = await axiosInstance.post('/auth/refresh');
            const { token } = response.data;
            localStorage.setItem('token', token);
            return token;
        } catch (error) {
            authService.logout();
            throw error;
        }
    },
};

export default authService;
