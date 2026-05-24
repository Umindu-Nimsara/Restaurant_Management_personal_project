import React, { useState, useCallback } from 'react';
import Sidebar from './Sidebar';
import Navbar from './Navbar';
import './Layout.css';

/**
 * Layout
 *
 * The main authenticated shell that wraps all protected pages.
 *
 * Responsibilities:
 *   - Owns sidebar collapsed / mobile-open state
 *   - Passes control callbacks down to Sidebar and Navbar
 *   - Renders the sticky Navbar above the page content
 *   - Provides the scrollable `.layout__content` area for child pages
 *
 * Usage (in App.jsx):
 *   <Layout>
 *     <Dashboard />
 *   </Layout>
 *
 * Props:
 *   children {React.ReactNode} – Page content to render inside the main area
 */
const Layout = ({ children }) => {
    // Desktop: sidebar collapsed to icon-only mode
    const [collapsed, setCollapsed] = useState(false);

    // Mobile: sidebar shown as overlay drawer
    const [mobileOpen, setMobileOpen] = useState(false);

    const toggleCollapse = useCallback(() => setCollapsed((c) => !c), []);
    const toggleMobile = useCallback(() => setMobileOpen((o) => !o), []);
    const closeMobile = useCallback(() => setMobileOpen(false), []);

    return (
        <div
            className={[
                'layout',
                collapsed ? 'layout--collapsed' : '',
                mobileOpen ? 'layout--mobile-open' : '',
            ].join(' ')}
        >
            {/* ── Sidebar ─────────────────────────────────────── */}
            <Sidebar
                collapsed={collapsed}
                mobileOpen={mobileOpen}
                onClose={closeMobile}
            />

            {/* ── Right panel: Navbar + scrollable page area ──── */}
            <div className="layout__body">
                <Navbar
                    onMenuToggle={toggleMobile}
                    sidebarCollapsed={collapsed}
                    onSidebarCollapse={toggleCollapse}
                />

                <main className="layout__content" id="main-content" tabIndex={-1}>
                    {children}
                </main>
            </div>
        </div>
    );
};

export default Layout;
