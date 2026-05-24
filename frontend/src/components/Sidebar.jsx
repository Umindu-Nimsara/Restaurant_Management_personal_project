import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { getNavForRole } from '../config/navigationConfig';
import './Sidebar.css';

/**
 * Sidebar
 *
 * Props:
 *   collapsed  {boolean}            – Whether the sidebar is in icon-only mode
 *   mobileOpen {boolean}            – Whether the mobile overlay is showing
 *   onClose    {() => void}         – Called when mobile overlay backdrop is clicked
 */
const Sidebar = ({ collapsed, mobileOpen, onClose }) => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const sections = getNavForRole(user?.role);

    const handleLogout = () => {
        logout();
        navigate('/login');
    };

    return (
        <>
            {/* Mobile backdrop */}
            {mobileOpen && (
                <div className="sidebar-backdrop" onClick={onClose} aria-hidden="true" />
            )}

            <aside
                className={[
                    'sidebar',
                    collapsed ? 'sidebar--collapsed' : '',
                    mobileOpen ? 'sidebar--mobile-open' : '',
                ].join(' ')}
                aria-label="Main navigation"
            >
                {/* ── Brand ─────────────────────────────────────────── */}
                <div className="sidebar__header">
                    <span className="sidebar__logo" aria-hidden="true">🌊</span>
                    {!collapsed && (
                        <div className="sidebar__brand">
                            <span className="sidebar__brand-name">Blue Wave Co.</span>
                            <span className="sidebar__brand-tagline">Hotel Management</span>
                        </div>
                    )}
                </div>

                {/* ── Navigation ────────────────────────────────────── */}
                <nav className="sidebar__nav" aria-label="Site navigation">
                    {sections.map((section) => (
                        <div key={section.id} className="sidebar__section">
                            {/* Section divider label */}
                            {section.label && (
                                <div className="sidebar__section-label" aria-hidden="true">
                                    {collapsed ? (
                                        <span className="sidebar__section-line" />
                                    ) : (
                                        section.label
                                    )}
                                </div>
                            )}

                            {/* Items */}
                            {section.items.map((item) => (
                                <NavLink
                                    key={item.to}
                                    to={item.to}
                                    end={item.end}
                                    onClick={onClose} // close mobile drawer on nav
                                    className={({ isActive }) =>
                                        ['sidebar__item', isActive ? 'sidebar__item--active' : ''].join(' ')
                                    }
                                    title={collapsed ? item.label : undefined}
                                >
                                    <span className="sidebar__item-icon" aria-hidden="true">
                                        {item.icon}
                                    </span>
                                    {!collapsed && (
                                        <span className="sidebar__item-label">{item.label}</span>
                                    )}
                                    {/* Active indicator bar */}
                                    <span className="sidebar__item-bar" aria-hidden="true" />
                                </NavLink>
                            ))}
                        </div>
                    ))}
                </nav>

                {/* ── User / Logout ──────────────────────────────────── */}
                <div className="sidebar__footer">
                    {!collapsed && (
                        <div className="sidebar__user">
                            <div className="sidebar__avatar" aria-hidden="true">
                                {user?.username?.charAt(0)?.toUpperCase() ?? '?'}
                            </div>
                            <div className="sidebar__user-info">
                                <span className="sidebar__user-name">{user?.fullName || user?.username}</span>
                                <span
                                    className={`sidebar__role sidebar__role--${user?.role?.toLowerCase()}`}
                                >
                                    {user?.role}
                                </span>
                            </div>
                        </div>
                    )}

                    {collapsed && (
                        /* Collapsed: just the avatar */
                        <div className="sidebar__avatar sidebar__avatar--centered" title={user?.username}>
                            {user?.username?.charAt(0)?.toUpperCase() ?? '?'}
                        </div>
                    )}

                    <button
                        id="sidebar-logout-btn"
                        className="sidebar__logout"
                        onClick={handleLogout}
                        title="Logout"
                        aria-label="Logout"
                    >
                        <span aria-hidden="true">🚪</span>
                        {!collapsed && <span>Logout</span>}
                    </button>
                </div>
            </aside>
        </>
    );
};

export default Sidebar;
