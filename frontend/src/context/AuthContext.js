import React, { createContext, useState, useContext, useEffect } from 'react';
import authService from '../services/authService';

/**
 * Authentication Context
 * Provides global authentication state and methods
 */
const AuthContext = createContext(null);

/**
 * Custom hook to use Auth Context
 * @returns {Object} - Auth context value
 */
export const useAuth = () => {
    const context = useContext(AuthContext);

    if (!context) {
        throw new Error('useAuth must be used within an AuthProvider');
    }

    return context;
};

/**
 * Authentication Provider Component
 * Wraps the app to provide auth state globally
 */
export const AuthProvider = ({ children }) => {
    const [user, setUser] = useState(null);
    const [loading, setLoading] = useState(true);
    const [isAuthenticated, setIsAuthenticated] = useState(false);

    /**
     * Initialize auth state from localStorage
     */
    useEffect(() => {
        const initializeAuth = () => {
            const authenticated = authService.isAuthenticated();
            setIsAuthenticated(authenticated);

            if (authenticated) {
                const currentUser = authService.getCurrentUser();
                setUser(currentUser);
            }

            setLoading(false);
        };

        initializeAuth();
    }, []);

    /**
     * Login function
     * @param {Object} credentials - {username, password}
     * @returns {Promise}
     */
    const login = async (credentials) => {
        try {
            const response = await authService.login(credentials);
            setUser(response.user);
            setIsAuthenticated(true);
            return response;
        } catch (error) {
            setUser(null);
            setIsAuthenticated(false);
            throw error;
        }
    };

    /**
     * Register function
     * @param {Object} userData - {username, email, password, role}
     * @returns {Promise}
     */
    const register = async (userData) => {
        try {
            const response = await authService.register(userData);
            return response;
        } catch (error) {
            throw error;
        }
    };

    /**
     * Logout function
     */
    const logout = () => {
        authService.logout();
        setUser(null);
        setIsAuthenticated(false);
    };

    /**
     * Check if user has specific role
     * @param {string} role - Role to check
     * @returns {boolean}
     */
    const hasRole = (role) => {
        return authService.hasRole(role);
    };

    /**
     * Check if user has any of the specified roles
     * @param {Array<string>} roles - Array of roles
     * @returns {boolean}
     */
    const hasAnyRole = (roles) => {
        return authService.hasAnyRole(roles);
    };

    /**
     * Context value
     */
    const value = {
        user,
        isAuthenticated,
        loading,
        login,
        register,
        logout,
        hasRole,
        hasAnyRole,
    };

    return (
        <AuthContext.Provider value={value}>
            {!loading && children}
        </AuthContext.Provider>
    );
};

export default AuthContext;
