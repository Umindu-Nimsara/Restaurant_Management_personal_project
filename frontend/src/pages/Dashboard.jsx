import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import axios from '../config/axiosConfig';
import './Dashboard.css';

/**
 * Dashboard Component
 * Role-based dashboard that shows different content based on user role
 */
const Dashboard = () => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    const getRoleDashboard = () => {
        switch (user?.role) {
            case 'ADMIN':
                return <AdminDashboard />;
            case 'CHEF':
                return <ChefDashboard />;
            case 'WAITER':
                return <WaiterDashboard />;
            default:
                return <div>Unknown role</div>;
        }
    };

    return (
        <div className="dashboard-container">
            <nav className="dashboard-nav">
                <div className="nav-brand">
                    <span className="brand-icon">🌊</span>
                    <span>The Blue Wave Co.</span>
                </div>
                <div className="nav-user">
                    <span className="user-info">
                        <strong>{user?.username}</strong>
                        <small className={`role-badge role-${user?.role?.toLowerCase()}`}>
                            {user?.role}
                        </small>
                    </span>
                    <button onClick={handleLogout} className="logout-button">
                        Logout
                    </button>
                </div>
            </nav>

            <div className="dashboard-content">
                {getRoleDashboard()}
            </div>
        </div>
    );
};

/**
 * Admin Dashboard Component
 * Fetches and displays statistics for admin users
 */
const AdminDashboard = () => {
    const navigate = useNavigate();
    
    // State for dashboard statistics
    const [stats, setStats] = useState({
        totalUsers: 0,
        todayOrders: 0,
        monthRevenue: 0,
        activeMenuItems: 0
    });
    
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);

    // Fetch dashboard data on component mount
    useEffect(() => {
        console.log('🚀 AdminDashboard mounted - Starting data fetch...');
        fetchDashboardData();
    }, []);

    /**
     * Fetch all dashboard statistics
     */
    const fetchDashboardData = async () => {
        try {
            setLoading(true);
            setError(null);
            console.log('📊 Fetching dashboard statistics...');

            // Fetch all data in parallel
            const [usersResponse, menuResponse, ordersResponse] = await Promise.all([
                axios.get('/users').catch(err => {
                    console.error('❌ Users API error:', err);
                    return { data: [] };
                }),
                axios.get('/menu-items').catch(err => {
                    console.error('❌ Menu API error:', err);
                    return { data: [] };
                }),
                axios.get('/orders').catch(err => {
                    console.error('❌ Orders API error:', err);
                    return { data: [] };
                })
            ]);

            console.log('✅ Users data:', usersResponse.data);
            console.log('✅ Menu data:', menuResponse.data);
            console.log('✅ Orders data:', ordersResponse.data);

            // Calculate statistics
            const totalUsers = Array.isArray(usersResponse.data) ? usersResponse.data.length : 0;
            
            const activeMenuItems = Array.isArray(menuResponse.data)
                ? menuResponse.data.filter(item => item.isAvailable === true).length
                : 0;

            // Calculate today's orders
            const today = new Date().toISOString().split('T')[0];
            const todayOrders = Array.isArray(ordersResponse.data)
                ? ordersResponse.data.filter(order => {
                    if (!order.createdAt) return false;
                    const orderDate = order.createdAt.split('T')[0];
                    return orderDate === today;
                }).length
                : 0;

            // Calculate this month's revenue from completed orders
            const currentMonth = new Date().getMonth();
            const currentYear = new Date().getFullYear();
            const monthRevenue = Array.isArray(ordersResponse.data)
                ? ordersResponse.data
                    .filter(order => {
                        if (order.status !== 'COMPLETED' || !order.createdAt) return false;
                        const orderDate = new Date(order.createdAt);
                        return orderDate.getMonth() === currentMonth && 
                               orderDate.getFullYear() === currentYear;
                    })
                    .reduce((sum, order) => sum + (order.totalAmount || 0), 0)
                : 0;

            console.log('📈 Calculated stats:', {
                totalUsers,
                todayOrders,
                monthRevenue,
                activeMenuItems
            });

            // Update state
            setStats({
                totalUsers,
                todayOrders,
                monthRevenue,
                activeMenuItems
            });
            
            setLoading(false);
            console.log('✅ Dashboard data loaded successfully!');

        } catch (error) {
            console.error('❌ Error fetching dashboard data:', error);
            setError('Failed to load dashboard data. Please try again.');
            setLoading(false);
        }
    };

    // Loading state
    if (loading) {
        return (
            <div className="role-dashboard">
                <div className="dashboard-header">
                    <h1>👑 Admin Dashboard</h1>
                    <p>Loading dashboard data...</p>
                </div>
            </div>
        );
    }

    // Error state
    if (error) {
        return (
            <div className="role-dashboard">
                <div className="dashboard-header">
                    <h1>👑 Admin Dashboard</h1>
                    <p style={{ color: 'red' }}>{error}</p>
                    <button onClick={fetchDashboardData} className="action-button">
                        Retry
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="role-dashboard">
            <div className="dashboard-header">
                <h1>👑 Admin Dashboard</h1>
                <p>Full system access and management</p>
            </div>

            {/* Statistics Cards */}
            <div className="stats-grid">
                <div className="stat-card stat-users">
                    <div className="stat-icon">👥</div>
                    <div className="stat-content">
                        <h3>Users</h3>
                        <p className="stat-number">{stats.totalUsers}</p>
                        <small>Total users</small>
                    </div>
                </div>

                <div className="stat-card stat-orders">
                    <div className="stat-icon">📦</div>
                    <div className="stat-content">
                        <h3>Orders</h3>
                        <p className="stat-number">{stats.todayOrders}</p>
                        <small>Today</small>
                    </div>
                </div>

                <div className="stat-card stat-revenue">
                    <div className="stat-icon">💰</div>
                    <div className="stat-content">
                        <h3>Revenue</h3>
                        <p className="stat-number">
                            LKR {stats.monthRevenue.toLocaleString('en-US', {
                                minimumFractionDigits: 2,
                                maximumFractionDigits: 2
                            })}
                        </p>
                        <small>This month</small>
                    </div>
                </div>

                <div className="stat-card stat-menu">
                    <div className="stat-icon">🍔</div>
                    <div className="stat-content">
                        <h3>Menu Items</h3>
                        <p className="stat-number">{stats.activeMenuItems}</p>
                        <small>Active items</small>
                    </div>
                </div>
            </div>

            {/* Admin Actions */}
            <div className="actions-grid">
                <h2>Admin Actions</h2>
                <div className="action-cards">
                    <div className="action-card">
                        <h3>👥 User Management</h3>
                        <p>Create, edit, and manage user accounts</p>
                        <button className="action-button" onClick={() => navigate('/users')}>
                            Manage Users
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>🍽️ Menu Management</h3>
                        <p>Add, update, and remove menu items</p>
                        <button className="action-button" onClick={() => navigate('/menu')}>
                            Manage Menu
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>📊 Reports</h3>
                        <p>View analytics and generate reports</p>
                        <button className="action-button" onClick={() => navigate('/orders/analytics')}>
                            View Reports
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>📦 Inventory</h3>
                        <p>Manage restaurant inventory</p>
                        <button className="action-button" onClick={() => navigate('/inventory')}>
                            Manage Inventory
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

/**
 * Chef Dashboard Component
 */
const ChefDashboard = () => {
    const navigate = useNavigate();

    return (
        <div className="role-dashboard">
            <div className="dashboard-header">
                <h1>👨‍🍳 Chef Dashboard</h1>
                <p>Kitchen operations and menu management</p>
            </div>

            <div className="stats-grid">
                <div className="stat-card stat-orders">
                    <div className="stat-icon">🍳</div>
                    <div className="stat-content">
                        <h3>Active Orders</h3>
                        <p className="stat-number">12</p>
                        <small>Currently cooking</small>
                    </div>
                </div>

                <div className="stat-card stat-pending">
                    <div className="stat-icon">⏰</div>
                    <div className="stat-content">
                        <h3>Pending</h3>
                        <p className="stat-number">5</p>
                        <small>Waiting to cook</small>
                    </div>
                </div>

                <div className="stat-card stat-inventory">
                    <div className="stat-icon">📦</div>
                    <div className="stat-content">
                        <h3>Low Stock</h3>
                        <p className="stat-number">8</p>
                        <small>Items to reorder</small>
                    </div>
                </div>
            </div>

            <div className="actions-grid">
                <h2>Chef Actions</h2>
                <div className="action-cards">
                    <div className="action-card">
                        <h3>📋 View Orders</h3>
                        <p>See all active kitchen orders</p>
                        <button className="action-button" onClick={() => navigate('/orders/active')}>
                            View Orders
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>🍽️ Update Menu</h3>
                        <p>Modify menu items and prices</p>
                        <button className="action-button" onClick={() => navigate('/menu')}>
                            Update Menu
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>📦 Check Inventory</h3>
                        <p>View and update stock levels</p>
                        <button className="action-button" onClick={() => navigate('/inventory')}>
                            View Inventory
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

/**
 * Waiter Dashboard Component
 */
const WaiterDashboard = () => {
    const navigate = useNavigate();

    return (
        <div className="role-dashboard">
            <div className="dashboard-header">
                <h1>🧑‍💼 Waiter Dashboard</h1>
                <p>Customer service and order management</p>
            </div>

            <div className="stats-grid">
                <div className="stat-card stat-tables">
                    <div className="stat-icon">🪑</div>
                    <div className="stat-content">
                        <h3>Active Tables</h3>
                        <p className="stat-number">18</p>
                        <small>Currently serving</small>
                    </div>
                </div>

                <div className="stat-card stat-orders">
                    <div className="stat-icon">📝</div>
                    <div className="stat-content">
                        <h3>My Orders</h3>
                        <p className="stat-number">23</p>
                        <small>Today's orders</small>
                    </div>
                </div>

                <div className="stat-card stat-reservations">
                    <div className="stat-icon">📅</div>
                    <div className="stat-content">
                        <h3>Reservations</h3>
                        <p className="stat-number">15</p>
                        <small>Today</small>
                    </div>
                </div>
            </div>

            <div className="actions-grid">
                <h2>Waiter Actions</h2>
                <div className="action-cards">
                    <div className="action-card">
                        <h3>➕ New Order</h3>
                        <p>Create a new customer order</p>
                        <button className="action-button" onClick={() => navigate('/orders/create')}>
                            Create Order
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>📋 View Orders</h3>
                        <p>See all active orders</p>
                        <button className="action-button" onClick={() => navigate('/orders/active')}>
                            View Orders
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>📅 Reservations</h3>
                        <p>Manage table reservations</p>
                        <button className="action-button" onClick={() => navigate('/reservations/list')}>
                            Manage Reservations
                        </button>
                    </div>
                    <div className="action-card">
                        <h3>🍽️ View Menu</h3>
                        <p>Browse restaurant menu</p>
                        <button className="action-button" onClick={() => navigate('/menu')}>
                            View Menu
                        </button>
                    </div>
                </div>
            </div>
        </div>
    );
};

export default Dashboard;
