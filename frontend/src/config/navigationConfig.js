/**
 * navigationConfig.js
 *
 * Single source of truth for the application's navigation structure.
 *
 * Each section is a group that renders with a divider label in the sidebar.
 * Each item can carry:
 *   - to       {string}   – React Router path
 *   - label    {string}   – Displayed text and breadcrumb segment
 *   - icon     {string}   – Emoji / SVG string icon
 *   - roles    {string[]} – Which roles can see this item (omit = everyone)
 *   - end      {boolean}  – Pass `end` to NavLink (exact match, default true for root paths)
 *   - badge    {string}   – Optional badge key (resolved at runtime by Sidebar)
 *
 * Roles: 'ADMIN' | 'CHEF' | 'WAITER'
 */

export const ALL_ROLES = ['ADMIN', 'CHEF', 'WAITER'];

export const NAV_SECTIONS = [
    // ── Core ────────────────────────────────────────────────────────────────
    {
        id: 'core',
        label: null, // no divider for the first section
        items: [
            {
                to: '/dashboard',
                label: 'Dashboard',
                icon: '⊞',
                roles: ALL_ROLES,
                end: true,
            },
        ],
    },

    // ── Menu & Food ──────────────────────────────────────────────────────────
    {
        id: 'food',
        label: 'Food & Menu',
        items: [
            {
                to: '/menu',
                label: 'Menu Management',
                icon: '🍽️',
                roles: ['ADMIN'],
            },
        ],
    },

    // ── Inventory ────────────────────────────────────────────────────────────
    {
        id: 'inventory',
        label: 'Inventory',
        items: [
            {
                to: '/inventory',
                label: 'Inventory',
                icon: '📦',
                roles: ['ADMIN', 'CHEF'],
            },
        ],
    },

    // ── Orders ───────────────────────────────────────────────────────────────
    {
        id: 'orders',
        label: 'Orders',
        items: [
            {
                to: '/orders/create',
                label: 'New Order',
                icon: '➕',
                roles: ['ADMIN', 'WAITER'],
            },
            {
                to: '/orders/active',
                label: 'Kitchen (KDS)',
                icon: '📺',
                roles: ALL_ROLES,
            },
            {
                to: '/orders/history',
                label: 'Order History',
                icon: '🗂️',
                roles: ['ADMIN', 'WAITER'],
            },
            {
                to: '/orders/analytics',
                label: 'Analytics',
                icon: '📊',
                roles: ['ADMIN'],
            },
        ],
    },

    // ── Reservations ─────────────────────────────────────────────────────────
    {
        id: 'reservations',
        label: 'Reservations',
        items: [
            {
                to: '/reservations/calendar',
                label: 'Calendar',
                icon: '📅',
                roles: ['ADMIN', 'WAITER'],
            },
            {
                to: '/reservations/list',
                label: 'All Reservations',
                icon: '📋',
                roles: ['ADMIN', 'WAITER'],
            },
            {
                to: '/reservations/waitlist',
                label: 'Waitlist',
                icon: '⏳',
                roles: ['ADMIN', 'WAITER'],
            },
        ],
    },

    // ── Admin ────────────────────────────────────────────────────────────────
    {
        id: 'admin',
        label: 'Administration',
        items: [
            {
                to: '/suppliers',
                label: 'Suppliers',
                icon: '🚚',
                roles: ['ADMIN'],
            },
            {
                to: '/users',
                label: 'Users',
                icon: '👥',
                roles: ['ADMIN'],
            },
        ],
    },
];

/**
 * Flat list of all nav items (useful for breadcrumb resolution).
 */
export const ALL_NAV_ITEMS = NAV_SECTIONS.flatMap((s) => s.items);

/**
 * Returns only the nav sections/items visible to a given role.
 *
 * @param {string} role - The user's role string, e.g. 'ADMIN'
 * @returns {Array} - Filtered sections (sections with no visible items are dropped)
 */
export function getNavForRole(role) {
    return NAV_SECTIONS.map((section) => ({
        ...section,
        items: section.items.filter(
            (item) => !item.roles || item.roles.includes(role)
        ),
    })).filter((section) => section.items.length > 0);
}

/**
 * Resolve a breadcrumb trail from a pathname.
 *
 * e.g. '/orders/history' → [
 *   { label: 'Orders', path: null },          ← section
 *   { label: 'Order History', path: '/orders/history' }
 * ]
 *
 * @param {string} pathname - Current window.location.pathname
 * @returns {Array<{ label: string, path: string|null }>}
 */
export function resolveBreadcrumbs(pathname) {
    const crumbs = [{ label: 'Home', path: '/dashboard' }];

    // Find the matching nav item
    for (const section of NAV_SECTIONS) {
        const match = section.items.find((item) => {
            // Exact match OR the pathname starts with the item path
            return pathname === item.to || pathname.startsWith(item.to + '/');
        });

        if (match) {
            if (section.label) {
                crumbs.push({ label: section.label, path: null });
            }
            crumbs.push({ label: match.label, path: match.to });
            break;
        }
    }

    return crumbs;
}
