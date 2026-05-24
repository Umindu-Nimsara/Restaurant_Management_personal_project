import React, { useState, useEffect } from 'react';
import userService from '../services/userService';
import { useAuth } from '../context/AuthContext';
import './UsersPage.css';

const UsersPage = () => {
    const [users, setUsers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [notification, setNotification] = useState(null);
    const [searchTerm, setSearchTerm] = useState('');
    const [roleFilter, setRoleFilter] = useState('');
    const { user: currentUser } = useAuth();

    useEffect(() => {
        fetchUsers();
    }, []);

    const fetchUsers = async () => {
        try {
            setLoading(true);
            const response = await userService.getAllUsers();
            setUsers(response.data || []);
        } catch (error) {
            console.error('Error fetching users:', error);
            showNotif('Failed to load users. You may need admin privileges.', 'error');
        } finally {
            setLoading(false);
        }
    };

    const showNotif = (message, type = 'success') => {
        setNotification({ message, type });
        setTimeout(() => setNotification(null), 3000);
    };

    const handleRoleChange = async (userId, newRole) => {
        try {
            await userService.updateUserRole(userId, newRole);
            showNotif('Role updated successfully!');
            fetchUsers();
        } catch (error) {
            showNotif('Failed to update role', 'error');
        }
    };

    const handleDelete = async (userId, username) => {
        if (currentUser?.username === username) {
            showNotif('Cannot delete your own account!', 'error');
            return;
        }
        if (window.confirm(`Are you sure you want to delete user "${username}"?`)) {
            try {
                await userService.deleteUser(userId);
                showNotif('User deleted successfully!');
                fetchUsers();
            } catch (error) {
                showNotif('Failed to delete user', 'error');
            }
        }
    };

    const filteredUsers = users.filter(u => {
        const matchSearch = !searchTerm ||
            (u.username || '').toLowerCase().includes(searchTerm.toLowerCase()) ||
            (u.fullName || '').toLowerCase().includes(searchTerm.toLowerCase()) ||
            (u.email || '').toLowerCase().includes(searchTerm.toLowerCase());
        const matchRole = !roleFilter || u.role === roleFilter;
        return matchSearch && matchRole;
    });

    const getRoleBadge = (role) => {
        const colors = {
            ADMIN: { bg: '#667eea', icon: '👑' },
            CHEF: { bg: '#f59e0b', icon: '👨‍🍳' },
            WAITER: { bg: '#10b981', icon: '🧑‍💼' },
        };
        const config = colors[role] || { bg: '#94a3b8', icon: '👤' };
        return (
            <span className="up-role-badge" style={{ background: config.bg }}>
                {config.icon} {role}
            </span>
        );
    };

    const getUserAvatar = (user) => {
        const initials = (user.fullName || user.username || 'U')
            .split(' ')
            .map(n => n[0])
            .join('')
            .substring(0, 2)
            .toUpperCase();
        const colors = ['#667eea', '#f59e0b', '#10b981', '#f43f5e', '#8b5cf6', '#06b6d4'];
        const colorIndex = (user.username || '').charCodeAt(0) % colors.length;
        return (
            <div className="up-avatar" style={{ background: colors[colorIndex] }}>
                {initials}
            </div>
        );
    };

    return (
        <div className="users-page">
            {notification && (
                <div className={`up-notification up-notif-${notification.type}`}>
                    {notification.message}
                </div>
            )}

            <div className="up-header">
                <div>
                    <h1>👥 User Management</h1>
                    <p>Manage system users and their roles</p>
                </div>
                <div className="up-stats">
                    <div className="up-stat">
                        <span className="up-stat-num">{users.length}</span>
                        <span className="up-stat-label">Total Users</span>
                    </div>
                    <div className="up-stat">
                        <span className="up-stat-num">{users.filter(u => u.role === 'ADMIN').length}</span>
                        <span className="up-stat-label">Admins</span>
                    </div>
                    <div className="up-stat">
                        <span className="up-stat-num">{users.filter(u => u.role === 'CHEF').length}</span>
                        <span className="up-stat-label">Chefs</span>
                    </div>
                    <div className="up-stat">
                        <span className="up-stat-num">{users.filter(u => u.role === 'WAITER').length}</span>
                        <span className="up-stat-label">Waiters</span>
                    </div>
                </div>
            </div>

            <div className="up-controls">
                <input
                    type="text"
                    placeholder="🔍 Search users..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="up-search"
                />
                <select
                    value={roleFilter}
                    onChange={(e) => setRoleFilter(e.target.value)}
                    className="up-filter"
                >
                    <option value="">All Roles</option>
                    <option value="ADMIN">👑 Admin</option>
                    <option value="CHEF">👨‍🍳 Chef</option>
                    <option value="WAITER">🧑‍💼 Waiter</option>
                </select>
            </div>

            {loading ? (
                <div className="up-loading">
                    <div className="up-spinner"></div>
                    <p>Loading users...</p>
                </div>
            ) : filteredUsers.length === 0 ? (
                <div className="up-empty">
                    <span>👥</span>
                    <h3>No Users Found</h3>
                    <p>No users match your search criteria</p>
                </div>
            ) : (
                <div className="up-table-wrapper">
                    <table className="up-table">
                        <thead>
                            <tr>
                                <th>User</th>
                                <th>Email</th>
                                <th>Role</th>
                                <th>Change Role</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            {filteredUsers.map(user => (
                                <tr key={user.id || user.username} className={currentUser?.username === user.username ? 'up-current-user' : ''}>
                                    <td>
                                        <div className="up-user-cell">
                                            {getUserAvatar(user)}
                                            <div>
                                                <strong>{user.fullName || user.username}</strong>
                                                <small>@{user.username}</small>
                                            </div>
                                        </div>
                                    </td>
                                    <td className="up-email">{user.email || '—'}</td>
                                    <td>{getRoleBadge(user.role)}</td>
                                    <td>
                                        <select
                                            className="up-role-select"
                                            value={user.role}
                                            onChange={(e) => handleRoleChange(user.id, e.target.value)}
                                            disabled={currentUser?.username === user.username}
                                        >
                                            <option value="ADMIN">Admin</option>
                                            <option value="CHEF">Chef</option>
                                            <option value="WAITER">Waiter</option>
                                        </select>
                                    </td>
                                    <td>
                                        <button
                                            className="up-btn-delete"
                                            onClick={() => handleDelete(user.id, user.username)}
                                            disabled={currentUser?.username === user.username}
                                            title={currentUser?.username === user.username ? 'Cannot delete yourself' : 'Delete user'}
                                        >
                                            🗑️ Delete
                                        </button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    );
};

export default UsersPage;
