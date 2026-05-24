import axios from 'axios';

/**
 * Axios instance configured for the Restaurant Management API
 * Base URL points to Spring Boot backend
 * Automatically adds JWT token to all requests
 */
const axiosInstance = axios.create({
    baseURL: process.env.NODE_ENV === 'production' 
        ? 'https://restaurant-backend.onrender.com/api'  // Update this with your Render backend URL
        : '/api', // Proxy configured in package.json for development
    headers: {
        'Content-Type': 'application/json',
    },
});

/**
 * Request Interceptor
 * Automatically adds JWT token to all outgoing requests
 */
axiosInstance.interceptors.request.use(
    (config) => {
        const token = localStorage.getItem('token');

        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

/**
 * Response Interceptor
 * Handles token expiration and authentication errors
 */
axiosInstance.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        if (error.response) {
            // Token expired or invalid
            if (error.response.status === 401) {
                // Clear auth data
                localStorage.removeItem('token');
                localStorage.removeItem('user');

                // Redirect to login
                if (window.location.pathname !== '/login') {
                    window.location.href = '/login';
                }
            }

            // Forbidden - insufficient permissions
            if (error.response.status === 403) {
                console.error('Access denied: Insufficient permissions');
            }
        }

        return Promise.reject(error);
    }
);

export default axiosInstance;
