import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Protected Route Component
 * Redirects to login if user is not authenticated
 * Optionally checks for specific roles
 * 
 * Usage:
 * <ProtectedRoute>
 *   <Dashboard />
 * </ProtectedRoute>
 * 
 * <ProtectedRoute requiredRole="ADMIN">
 *   <AdminPanel />
 * </ProtectedRoute>
 * 
 * <ProtectedRoute requiredRoles={['ADMIN', 'CHEF']}>
 *   <InventoryPage />
 * </ProtectedRoute>
 */
const ProtectedRoute = ({ children, requiredRole, requiredRoles }) => {
    const { isAuthenticated, user, hasRole, hasAnyRole } = useAuth();

    // Not authenticated - redirect to login
    if (!isAuthenticated) {
        return <Navigate to="/login" replace />;
    }

    // Check for specific role if required
    if (requiredRole && !hasRole(requiredRole)) {
        return (
            <div style={styles.accessDenied}>
                <div style={styles.card}>
                    <h1>🚫 Access Denied</h1>
                    <p>You don't have permission to access this page.</p>
                    <p>Required role: <strong>{requiredRole}</strong></p>
                    <p>Your role: <strong>{user?.role}</strong></p>
                    <button style={styles.backButton} onClick={() => window.history.back()}>
                        Go Back
                    </button>
                </div>
            </div>
        );
    }

    // Check for any of the required roles
    if (requiredRoles && !hasAnyRole(requiredRoles)) {
        return (
            <div style={styles.accessDenied}>
                <div style={styles.card}>
                    <h1>🚫 Access Denied</h1>
                    <p>You don't have permission to access this page.</p>
                    <p>Required roles: <strong>{requiredRoles.join(', ')}</strong></p>
                    <p>Your role: <strong>{user?.role}</strong></p>
                    <button style={styles.backButton} onClick={() => window.history.back()}>
                        Go Back
                    </button>
                </div>
            </div>
        );
    }

    // Authenticated and has required role - render children
    return children;
};

const styles = {
    accessDenied: {
        display: 'flex',
        justifyContent: 'center',
        alignItems: 'center',
        minHeight: '100vh',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        padding: '20px',
    },
    card: {
        background: 'white',
        borderRadius: '12px',
        padding: '40px',
        maxWidth: '500px',
        textAlign: 'center',
        boxShadow: '0 10px 40px rgba(0,0,0,0.2)',
    },
    backButton: {
        marginTop: '20px',
        padding: '12px 30px',
        background: '#667eea',
        color: 'white',
        border: 'none',
        borderRadius: '8px',
        fontSize: '16px',
        cursor: 'pointer',
        transition: 'all 0.3s ease',
    },
};

export default ProtectedRoute;
