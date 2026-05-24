import React, { useState, useRef, useEffect } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { resolveBreadcrumbs } from '../config/navigationConfig';
import './Navbar.css';

/**
 * Navbar
 *
 * Top navigation bar containing:
 *   - Mobile hamburger button (calls onMenuToggle)
 *   - Dynamic breadcrumbs (from current route)
 *   - Current date/time
 *   - User profile dropdown (with logout)
 *
 * Props:
 *   onMenuToggle  {() => void} – Toggle mobile sidebar
 *   sidebarCollapsed {boolean}
 *   onSidebarCollapse {() => void} – Desktop collapse toggle
 */
const Navbar = ({ onMenuToggle, sidebarCollapsed, onSidebarCollapse }) => {
    const { user, logout } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    const [dropdownOpen, setDropdownOpen] = useState(false);
    const [currentTime, setCurrentTime] = useState(new Date());
    const dropdownRef = useRef(null);

    // ── Breadcrumbs ──────────────────────────────────────────────────────────
    const breadcrumbs = resolveBreadcrumbs(location.pathname);

    // ── Live clock ───────────────────────────────────────────────────────────
    useEffect(() => {
        const timer = setInterval(() => setCurrentTime(new Date()), 60_000);
        return () => clearInterval(timer);
    }, []);

    const formattedTime = currentTime.toLocaleTimeString('en-IN', {
        hour: '2-digit',
        minute: '2-digit',
        hour12: true,
    });
    const formattedDate = currentTime.toLocaleDateString('en-IN', {
        weekday: 'short',
        day: 'numeric',
        month: 'short',
    });

    // ── Dropdown close on outside click ──────────────────────────────────────
    useEffect(() => {
        const handleClickOutside = (e) => {
            if (dropdownRef.current && !dropdownRef.current.contains(e.target)) {
                setDropdownOpen(false);
            }
        };
        if (dropdownOpen) {
            document.addEventListener('mousedown', handleClickOutside);
        }
        return () => document.removeEventListener('mousedown', handleClickOutside);
    }, [dropdownOpen]);

    const handleLogout = () => {
        setDropdownOpen(false);
        logout();
        navigate('/login');
    };

    // ── Role colour key ───────────────────────────────────────────────────────
    const roleClass = `navbar__role--${user?.role?.toLowerCase()}`;

    return (
        <header className="navbar" role="banner">
            {/* Left – hamburger + collapse toggle + breadcrumbs */}
            <div className="navbar__left">
                {/* Mobile hamburger */}
                <button
                    id="navbar-mobile-menu-btn"
                    className="navbar__icon-btn navbar__hamburger"
                    onClick={onMenuToggle}
                    aria-label="Toggle navigation menu"
                    title="Menu"
                >
                    <span className="hamburger-line" />
                    <span className="hamburger-line" />
                    <span className="hamburger-line" />
                </button>

                {/* Desktop collapse toggle */}
                <button
                    id="navbar-sidebar-collapse-btn"
                    className="navbar__icon-btn navbar__collapse-btn"
                    onClick={onSidebarCollapse}
                    aria-label={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
                    title={sidebarCollapsed ? 'Expand sidebar' : 'Collapse sidebar'}
                >
                    {sidebarCollapsed ? '▶' : '◀'}
                </button>

                {/* Breadcrumbs */}
                <nav className="navbar__breadcrumbs" aria-label="Breadcrumb">
                    <ol className="breadcrumb-list">
                        {breadcrumbs.map((crumb, idx) => {
                            const isLast = idx === breadcrumbs.length - 1;
                            return (
                                <li key={idx} className="breadcrumb-item">
                                    {!isLast && crumb.path ? (
                                        <button
                                            className="breadcrumb-link"
                                            onClick={() => navigate(crumb.path)}
                                        >
                                            {crumb.label}
                                        </button>
                                    ) : (
                                        <span
                                            className={`breadcrumb-current ${isLast ? 'breadcrumb-current--active' : ''}`}
                                            aria-current={isLast ? 'page' : undefined}
                                        >
                                            {crumb.label}
                                        </span>
                                    )}
                                    {!isLast && (
                                        <span className="breadcrumb-sep" aria-hidden="true">/</span>
                                    )}
                                </li>
                            );
                        })}
                    </ol>
                </nav>
            </div>

            {/* Right – clock + user profile */}
            <div className="navbar__right">
                {/* Clock */}
                <div className="navbar__clock" aria-label="Current time">
                    <span className="navbar__clock-time">{formattedTime}</span>
                    <span className="navbar__clock-date">{formattedDate}</span>
                </div>

                {/* Divider */}
                <div className="navbar__divider" aria-hidden="true" />

                {/* Profile dropdown */}
                <div className="navbar__profile" ref={dropdownRef}>
                    <button
                        id="navbar-profile-btn"
                        className="navbar__profile-trigger"
                        onClick={() => setDropdownOpen((o) => !o)}
                        aria-haspopup="true"
                        aria-expanded={dropdownOpen}
                        aria-label="User profile menu"
                    >
                        <div className="navbar__avatar">
                            {user?.username?.charAt(0)?.toUpperCase() ?? '?'}
                        </div>
                        <div className="navbar__user-text">
                            <span className="navbar__user-name">
                                {user?.fullName || user?.username}
                            </span>
                            <span className={`navbar__role ${roleClass}`}>
                                {user?.role}
                            </span>
                        </div>
                        <span className={`navbar__chevron ${dropdownOpen ? 'navbar__chevron--up' : ''}`} aria-hidden="true">
                            ▾
                        </span>
                    </button>

                    {/* Dropdown menu */}
                    {dropdownOpen && (
                        <div className="navbar__dropdown" role="menu" aria-label="Profile options">
                            {/* User info header */}
                            <div className="dropdown__header">
                                <div className="dropdown__avatar">
                                    {user?.username?.charAt(0)?.toUpperCase() ?? '?'}
                                </div>
                                <div>
                                    <p className="dropdown__user-name">
                                        {user?.fullName || user?.username}
                                    </p>
                                    <p className="dropdown__user-email">{user?.email}</p>
                                </div>
                            </div>

                            <div className="dropdown__divider" />

                            {/* Menu items */}
                            <button
                                id="navbar-profile-option-profile"
                                className="dropdown__item"
                                role="menuitem"
                                onClick={() => { setDropdownOpen(false); navigate('/profile'); }}
                            >
                                <span aria-hidden="true">👤</span> My Profile
                            </button>

                            <button
                                id="navbar-profile-option-settings"
                                className="dropdown__item"
                                role="menuitem"
                                onClick={() => { setDropdownOpen(false); navigate('/settings'); }}
                            >
                                <span aria-hidden="true">⚙️</span> Settings
                            </button>

                            <div className="dropdown__divider" />

                            <button
                                id="navbar-profile-option-logout"
                                className="dropdown__item dropdown__item--danger"
                                role="menuitem"
                                onClick={handleLogout}
                            >
                                <span aria-hidden="true">🚪</span> Logout
                            </button>
                        </div>
                    )}
                </div>
            </div>
        </header>
    );
};

export default Navbar;
