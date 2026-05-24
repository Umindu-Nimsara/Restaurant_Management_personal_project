import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';

/* ── Pages ── */
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import Dashboard from './pages/Dashboard';
import CreateOrderPage from './pages/CreateOrderPage';
import ActiveOrdersPage from './pages/ActiveOrdersPage';
import OrderHistoryPage from './pages/OrderHistoryPage';
import OrderAnalyticsPage from './pages/OrderAnalyticsPage';
import ReservationCalendarPage from './pages/ReservationCalendarPage';
import ReservationListPage from './pages/ReservationListPage';
import WaitlistPage from './pages/WaitlistPage';
import MenuListPage from './pages/MenuListPage';
import InventoryDashboard from './pages/InventoryDashboard';
import SuppliersPage from './pages/SuppliersPage';
import UsersPage from './pages/UsersPage';
import TestDashboard from './pages/TestDashboard';

import './App.css';

/* ── Thin helper: wraps a page in Layout + ProtectedRoute ─────────────────── */
const Protected = ({ roles, children }) => (
    <ProtectedRoute requiredRoles={roles}>
        <Layout>{children}</Layout>
    </ProtectedRoute>
);

/* ── App ─────────────────────────────────────────────────────────────────── */
function App() {
    return (
        <Router>
            <AuthProvider>
                <Routes>
                    {/* ── Public ───────────────────────────────────────── */}
                    <Route path="/login" element={<LoginPage />} />
                    <Route path="/register" element={<RegisterPage />} />

                    {/* ── Dashboard ────────────────────────────────────── */}
                    <Route
                        path="/dashboard"
                        element={
                            <Protected roles={['ADMIN', 'CHEF', 'WAITER']}>
                                <Dashboard />
                            </Protected>
                        }
                    />

                    {/* ── Menu Management (ADMIN) ──────────────────────── */}
                    <Route
                        path="/menu"
                        element={
                            <Protected roles={['ADMIN']}>
                                <MenuListPage />
                            </Protected>
                        }
                    />

                    {/* ── Inventory (ADMIN, CHEF) ──────────────────────── */}
                    <Route
                        path="/inventory"
                        element={
                            <Protected roles={['ADMIN', 'CHEF']}>
                                <InventoryDashboard />
                            </Protected>
                        }
                    />

                    {/* ── Orders ───────────────────────────────────────── */}
                    <Route
                        path="/orders/create"
                        element={
                            <Protected roles={['ADMIN', 'WAITER']}>
                                <CreateOrderPage />
                            </Protected>
                        }
                    />
                    <Route
                        path="/orders/active"
                        element={
                            <Protected roles={['ADMIN', 'CHEF', 'WAITER']}>
                                <ActiveOrdersPage />
                            </Protected>
                        }
                    />
                    <Route
                        path="/orders/history"
                        element={
                            <Protected roles={['ADMIN', 'WAITER']}>
                                <OrderHistoryPage />
                            </Protected>
                        }
                    />
                    <Route
                        path="/orders/analytics"
                        element={
                            <Protected roles={['ADMIN']}>
                                <OrderAnalyticsPage />
                            </Protected>
                        }
                    />

                    {/* ── Reservations (ADMIN, WAITER) ─────────────────── */}
                    <Route
                        path="/reservations/calendar"
                        element={
                            <Protected roles={['ADMIN', 'WAITER']}>
                                <ReservationCalendarPage />
                            </Protected>
                        }
                    />
                    <Route
                        path="/reservations/list"
                        element={
                            <Protected roles={['ADMIN', 'WAITER']}>
                                <ReservationListPage />
                            </Protected>
                        }
                    />
                    <Route
                        path="/reservations/waitlist"
                        element={
                            <Protected roles={['ADMIN', 'WAITER']}>
                                <WaitlistPage />
                            </Protected>
                        }
                    />

                    {/* ── Admin-only pages ── */}
                    <Route
                        path="/test-dashboard"
                        element={
                            <Protected roles={['ADMIN']}>
                                <TestDashboard />
                            </Protected>
                        }
                    />
                    <Route
                        path="/suppliers"
                        element={
                            <Protected roles={['ADMIN']}>
                                <SuppliersPage />
                            </Protected>
                        }
                    />
                    <Route
                        path="/users"
                        element={
                            <Protected roles={['ADMIN']}>
                                <UsersPage />
                            </Protected>
                        }
                    />

                    {/* ── Fallback ──────────────────────────────────────── */}
                    <Route path="/" element={<Navigate to="/dashboard" replace />} />
                    <Route path="*" element={<Navigate to="/dashboard" replace />} />
                </Routes>
            </AuthProvider>
        </Router>
    );
}

export default App;
