import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import menuService from '../services/menuService';
import MenuItemCard from '../components/MenuItemCard';
import AddEditMenuModal from '../components/AddEditMenuModal';
import { toast } from 'react-hot-toast';

/**
 * MenuListPage Component
 * 
 * Main page for managing menu items.
 * Features: Grid layout, search, filter, CRUD operations.
 */
const MenuListPage = () => {
    const { hasAnyRole } = useAuth();
    const canEdit = hasAnyRole(['ADMIN', 'CHEF']);

    // State
    const [menuItems, setMenuItems] = useState([]);
    const [filteredMenuItems, setFilteredMenuItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [editingItem, setEditingItem] = useState(null);
    const [modalLoading, setModalLoading] = useState(false);
    const [deleteConfirm, setDeleteConfirm] = useState(null);

    // Filters
    const [searchQuery, setSearchQuery] = useState('');
    const [selectedCategory, setSelectedCategory] = useState('ALL');
    const [showAvailableOnly, setShowAvailableOnly] = useState(false);

    const categories = [
        { value: 'ALL', label: 'All Categories', icon: '🍽️' },
        { value: 'STARTERS', label: 'Starters', icon: '🥗' },
        { value: 'MAIN_COURSE', label: 'Main Course', icon: '🍝' },
        { value: 'BEVERAGES', label: 'Beverages', icon: '🥤' },
        { value: 'DESSERTS', label: 'Desserts', icon: '🍰' }
    ];

    // Load menu items
    useEffect(() => {
        fetchMenuItems();
    }, []);

    // Apply filters
    useEffect(() => {
        applyFilters();
    }, [searchQuery, selectedCategory, showAvailableOnly, menuItems]);

    const fetchMenuItems = async () => {
        try {
            setLoading(true);
            const response = await menuService.getAllMenuItems();
            setMenuItems(response.data || []);
        } catch (error) {
            console.error('Error fetching menu items:', error);
            toast.error('Failed to load menu items');
        } finally {
            setLoading(false);
        }
    };

    const applyFilters = () => {
        let filtered = [...menuItems];

        // Category filter
        if (selectedCategory !== 'ALL') {
            filtered = filtered.filter((item) => item.category === selectedCategory);
        }

        // Availability filter
        if (showAvailableOnly) {
            filtered = filtered.filter((item) => item.isAvailable);
        }

        // Search filter
        if (searchQuery.trim()) {
            const query = searchQuery.toLowerCase();
            filtered = filtered.filter(
                (item) =>
                    item.name.toLowerCase().includes(query) ||
                    item.description?.toLowerCase().includes(query)
            );
        }

        setFilteredMenuItems(filtered);
    };

    const handleAddNew = () => {
        setEditingItem(null);
        setIsModalOpen(true);
    };

    const handleEdit = (item) => {
        setEditingItem(item);
        setIsModalOpen(true);
    };

    const handleDelete = (item) => {
        setDeleteConfirm(item);
    };

    const confirmDelete = async () => {
        if (!deleteConfirm) return;

        try {
            await menuService.deleteMenuItem(deleteConfirm.id);
            toast.success('Menu item deleted successfully');
            setDeleteConfirm(null);
            fetchMenuItems();
        } catch (error) {
            console.error('Error deleting menu item:', error);
            toast.error(error.response?.data?.message || 'Failed to delete menu item');
        }
    };

    const handleToggleAvailability = async (id) => {
        try {
            await menuService.toggleAvailability(id);
            toast.success('Availability updated');
            fetchMenuItems();
        } catch (error) {
            console.error('Error toggling availability:', error);
            toast.error('Failed to update availability');
        }
    };

    const handleViewDetails = (item) => {
        // You can navigate to details page or show modal
        toast('Details view coming soon!', { icon: 'ℹ️' });
    };

    const handleModalSubmit = async (data) => {
        try {
            setModalLoading(true);

            if (editingItem) {
                await menuService.updateMenuItem(editingItem.id, data);
                toast.success('Menu item updated successfully');
            } else {
                await menuService.createMenuItem(data);
                toast.success('Menu item created successfully');
            }

            setIsModalOpen(false);
            setEditingItem(null);
            fetchMenuItems();
        } catch (error) {
            console.error('Error saving menu item:', error);
            toast.error(error.response?.data?.message || 'Failed to save menu item');
        } finally {
            setModalLoading(false);
        }
    };

    return (
        <div className="min-h-screen bg-gradient-to-br from-purple-50 via-blue-50 to-pink-50">
            {/* Header */}
            <div className="bg-white shadow-md">
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
                    <div className="flex flex-col md:flex-row md:items-center md:justify-between">
                        <div>
                            <h1 className="text-3xl font-bold text-gray-900 flex items-center">
                                <span className="text-4xl mr-3">🍽️</span>
                                Menu Management
                            </h1>
                            <p className="mt-1 text-sm text-gray-600">
                                Manage your restaurant's menu items
                            </p>
                        </div>
                        {canEdit && (
                            <div className="mt-4 md:mt-0">
                                <button
                                    onClick={handleAddNew}
                                    className="w-full md:w-auto px-6 py-3 bg-gradient-to-r from-purple-600 to-blue-600 text-white rounded-lg hover:from-purple-700 hover:to-blue-700 transition-all shadow-lg hover:shadow-xl flex items-center justify-center font-medium"
                                >
                                    <svg className="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                                    </svg>
                                    Add New Item
                                </button>
                            </div>
                        )}
                    </div>
                </div>
            </div>

            {/* Filters */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
                {/* Search Bar */}
                <div className="mb-6">
                    <div className="relative">
                        <input
                            type="text"
                            value={searchQuery}
                            onChange={(e) => setSearchQuery(e.target.value)}
                            placeholder="Search menu items..."
                            className="w-full px-12 py-4 text-lg border border-gray-300 rounded-xl focus:ring-2 focus:ring-purple-500 focus:border-transparent shadow-sm"
                        />
                        <svg
                            className="absolute left-4 top-1/2 transform -translate-y-1/2 w-6 h-6 text-gray-400"
                            fill="none"
                            stroke="currentColor"
                            viewBox="0 0 24 24"
                        >
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                        </svg>
                        {searchQuery && (
                            <button
                                onClick={() => setSearchQuery('')}
                                className="absolute right-4 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600"
                            >
                                <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                                </svg>
                            </button>
                        )}
                    </div>
                </div>

                {/* Category Filters */}
                <div className="flex flex-wrap gap-3 mb-4">
                    {categories.map((category) => (
                        <button
                            key={category.value}
                            onClick={() => setSelectedCategory(category.value)}
                            className={`px-5 py-2.5 rounded-lg font-medium transition-all ${selectedCategory === category.value
                                    ? 'bg-gradient-to-r from-purple-600 to-blue-600 text-white shadow-lg'
                                    : 'bg-white text-gray-700 hover:bg-gray-100 border border-gray-300'
                                }`}
                        >
                            <span className="mr-2">{category.icon}</span>
                            {category.label}
                        </button>
                    ))}
                </div>

                {/* Availability Toggle */}
                <div className="flex items-center mb-6">
                    <input
                        type="checkbox"
                        id="availability-filter"
                        checked={showAvailableOnly}
                        onChange={(e) => setShowAvailableOnly(e.target.checked)}
                        className="w-5 h-5 text-purple-600 border-gray-300 rounded focus:ring-purple-500"
                    />
                    <label htmlFor="availability-filter" className="ml-2 text-sm font-medium text-gray-700">
                        Show available items only
                    </label>
                </div>

                {/* Results Count */}
                <div className="mb-4">
                    <p className="text-sm text-gray-600">
                        Showing <span className="font-semibold text-purple-600">{filteredMenuItems.length}</span> of{' '}
                        <span className="font-semibold">{menuItems.length}</span> items
                    </p>
                </div>
            </div>

            {/* Menu Items Grid */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 pb-12">
                {loading ? (
                    <div className="flex items-center justify-center py-20">
                        <div className="text-center">
                            <svg
                                className="animate-spin h-12 w-12 text-purple-600 mx-auto mb-4"
                                fill="none"
                                viewBox="0 0 24 24"
                            >
                                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                                <path
                                    className="opacity-75"
                                    fill="currentColor"
                                    d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                                ></path>
                            </svg>
                            <p className="text-gray-600">Loading menu items...</p>
                        </div>
                    </div>
                ) : filteredMenuItems.length === 0 ? (
                    <div className="text-center py-20">
                        <div className="text-6xl mb-4">🔍</div>
                        <h3 className="text-xl font-semibold text-gray-800 mb-2">No items found</h3>
                        <p className="text-gray-600 mb-6">
                            {searchQuery || selectedCategory !== 'ALL' || showAvailableOnly
                                ? 'Try adjusting your filters'
                                : 'Start by adding your first menu item'}
                        </p>
                        {canEdit && (
                            <button
                                onClick={handleAddNew}
                                className="px-6 py-3 bg-gradient-to-r from-purple-600 to-blue-600 text-white rounded-lg hover:from-purple-700 hover:to-blue-700 transition-all shadow-lg inline-flex items-center"
                            >
                                <svg className="w-5 h-5 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
                                </svg>
                                Add New Item
                            </button>
                        )}
                    </div>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {filteredMenuItems.map((item) => (
                            <MenuItemCard
                                key={item.id}
                                item={item}
                                onEdit={handleEdit}
                                onDelete={handleDelete}
                                onToggleAvailability={handleToggleAvailability}
                                onViewDetails={handleViewDetails}
                            />
                        ))}
                    </div>
                )}
            </div>

            {/* Add/Edit Modal */}
            <AddEditMenuModal
                isOpen={isModalOpen}
                onClose={() => {
                    setIsModalOpen(false);
                    setEditingItem(null);
                }}
                onSubmit={handleModalSubmit}
                initialData={editingItem}
                isLoading={modalLoading}
            />

            {/* Delete Confirmation Modal */}
            {deleteConfirm && (
                <div className="fixed inset-0 z-50 overflow-y-auto">
                    <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center">
                        <div className="fixed inset-0 transition-opacity bg-gray-500 bg-opacity-75"></div>

                        <div className="inline-block align-bottom bg-white rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
                            <div className="bg-white px-6 pt-5 pb-4">
                                <div className="sm:flex sm:items-start">
                                    <div className="mx-auto flex-shrink-0 flex items-center justify-center h-12 w-12 rounded-full bg-red-100 sm:mx-0 sm:h-10 sm:w-10">
                                        <svg className="h-6 w-6 text-red-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
                                        </svg>
                                    </div>
                                    <div className="mt-3 text-center sm:mt-0 sm:ml-4 sm:text-left">
                                        <h3 className="text-lg leading-6 font-medium text-gray-900">Delete Menu Item</h3>
                                        <div className="mt-2">
                                            <p className="text-sm text-gray-500">
                                                Are you sure you want to delete <strong>{deleteConfirm.name}</strong>? This action cannot be undone.
                                            </p>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div className="bg-gray-50 px-4 py-3 sm:px-6 sm:flex sm:flex-row-reverse gap-3">
                                <button
                                    onClick={confirmDelete}
                                    className="w-full inline-flex justify-center rounded-lg border border-transparent shadow-sm px-4 py-2 bg-red-600 text-base font-medium text-white hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 sm:ml-3 sm:w-auto sm:text-sm"
                                >
                                    Delete
                                </button>
                                <button
                                    onClick={() => setDeleteConfirm(null)}
                                    className="mt-3 w-full inline-flex justify-center rounded-lg border border-gray-300 shadow-sm px-4 py-2 bg-white text-base font-medium text-gray-700 hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-purple-500 sm:mt-0 sm:w-auto sm:text-sm"
                                >
                                    Cancel
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
};

export default MenuListPage;
