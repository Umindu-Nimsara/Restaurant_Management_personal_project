import React, { useState, useEffect } from 'react';
import inventoryService from '../services/inventoryService';
import InventoryTable from '../components/InventoryTable';
import AddEditIngredientModal from '../components/AddEditIngredientModal';
import StockAdjustmentModal from '../components/StockAdjustmentModal';
import WasteTrackingModal from '../components/WasteTrackingModal';
import InventoryChart from '../components/InventoryChart';
import AlertBadge from '../components/AlertBadge';

/**
 * InventoryDashboard Component
 * 
 * Main page for inventory management with search, filters, alerts, and charts.
 */
const InventoryDashboard = () => {
    const [ingredients, setIngredients] = useState([]);
    const [filteredIngredients, setFilteredIngredients] = useState([]);
    const [statistics, setStatistics] = useState(null);
    const [monthlyData, setMonthlyData] = useState([]);
    const [loading, setLoading] = useState(true);
    const [searchTerm, setSearchTerm] = useState('');
    const [categoryFilter, setCategoryFilter] = useState('');
    const [statusFilter, setStatusFilter] = useState('all');

    // Modal states
    const [isAddEditModalOpen, setIsAddEditModalOpen] = useState(false);
    const [isStockModalOpen, setIsStockModalOpen] = useState(false);
    const [isWasteModalOpen, setIsWasteModalOpen] = useState(false);
    const [selectedIngredient, setSelectedIngredient] = useState(null);

    // Fetch all data
    useEffect(() => {
        loadData();
    }, []);

    // Filter ingredients
    useEffect(() => {
        filterIngredients();
    }, [ingredients, searchTerm, categoryFilter, statusFilter]);

    const loadData = async () => {
        try {
            setLoading(true);
            const [ingredientsRes, statsRes, monthlyRes] = await Promise.all([
                inventoryService.getAllIngredients(),
                inventoryService.getStatistics(),
                inventoryService.getMonthlyReport(
                    new Date().getMonth() + 1,
                    new Date().getFullYear()
                ),
            ]);

            setIngredients(ingredientsRes.data || []);
            setStatistics(statsRes.data);
            setMonthlyData(monthlyRes.data?.ingredientUsages || []);
        } catch (error) {
            console.error('Error loading inventory data:', error);
            alert('Failed to load inventory data');
        } finally {
            setLoading(false);
        }
    };

    const filterIngredients = () => {
        let filtered = [...ingredients];

        // Search by name
        if (searchTerm) {
            filtered = filtered.filter((ing) =>
                ing.name.toLowerCase().includes(searchTerm.toLowerCase())
            );
        }

        // Filter by category
        if (categoryFilter) {
            filtered = filtered.filter(
                (ing) => ing.category === categoryFilter
            );
        }

        // Filter by status
        if (statusFilter !== 'all') {
            if (statusFilter === 'low-stock') {
                filtered = filtered.filter((ing) => ing.isLowStock);
            } else if (statusFilter === 'expiring') {
                filtered = filtered.filter((ing) => ing.isExpiringSoon);
            } else if (statusFilter === 'expired') {
                filtered = filtered.filter((ing) => ing.isExpired);
            }
        }

        setFilteredIngredients(filtered);
    };

    // Get unique categories
    const categories = [
        ...new Set(ingredients.map((ing) => ing.category).filter(Boolean)),
    ];

    // Handle Add/Edit
    const handleAddClick = () => {
        setSelectedIngredient(null);
        setIsAddEditModalOpen(true);
    };

    const handleEditClick = (ingredient) => {
        setSelectedIngredient(ingredient);
        setIsAddEditModalOpen(true);
    };

    const handleSaveIngredient = async (ingredientData) => {
        try {
            if (selectedIngredient) {
                await inventoryService.updateIngredient(
                    selectedIngredient.id,
                    ingredientData
                );
            } else {
                await inventoryService.createIngredient(ingredientData);
            }
            setIsAddEditModalOpen(false);
            loadData();
            alert(
                `Ingredient ${selectedIngredient ? 'updated' : 'added'} successfully!`
            );
        } catch (error) {
            console.error('Error saving ingredient:', error);
            alert('Failed to save ingredient');
        }
    };

    // Handle Stock Adjustment
    const handleAdjustStockClick = (ingredient) => {
        setSelectedIngredient(ingredient);
        setIsStockModalOpen(true);
    };

    const handleSaveStockAdjustment = async (ingredientId, adjustmentData) => {
        try {
            await inventoryService.adjustStock(ingredientId, adjustmentData);
            setIsStockModalOpen(false);
            loadData();
            alert('Stock adjusted successfully!');
        } catch (error) {
            console.error('Error adjusting stock:', error);
            alert('Failed to adjust stock');
        }
    };

    // Handle Waste Tracking
    const handleRecordWasteClick = (ingredient) => {
        setSelectedIngredient(ingredient);
        setIsWasteModalOpen(true);
    };

    const handleSaveWaste = async (wasteData) => {
        try {
            await inventoryService.recordWaste(wasteData);
            setIsWasteModalOpen(false);
            loadData();
            alert('Waste recorded successfully!');
        } catch (error) {
            console.error('Error recording waste:', error);
            alert('Failed to record waste');
        }
    };

    // Handle Delete
    const handleDeleteClick = async (ingredient) => {
        if (window.confirm(`Are you sure you want to delete "${ingredient.name}"?`)) {
            try {
                await inventoryService.deleteIngredient(ingredient.id);
                loadData();
                alert('Ingredient deleted successfully!');
            } catch (error) {
                console.error('Error deleting ingredient:', error);
                alert('Failed to delete ingredient');
            }
        }
    };

    if (loading) {
        return (
            <div className="flex items-center justify-center min-h-screen">
                <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-blue-600"></div>
            </div>
        );
    }

    return (
        <div className="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 p-6">
            <div className="max-w-7xl mx-auto">
                {/* Header */}
                <div className="mb-8">
                    <h1 className="text-4xl font-bold text-gray-900 mb-2">
                        📦 Inventory Management
                    </h1>
                    <p className="text-gray-600">
                        Manage your ingredients, track stock levels, and monitor wastage
                    </p>
                </div>

                {/* Statistics Cards */}
                {statistics && (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
                        <div className="bg-white rounded-lg shadow-md p-6 border-l-4 border-blue-500">
                            <div className="flex items-center justify-between">
                                <div>
                                    <p className="text-sm text-gray-600 mb-1">Total Items</p>
                                    <p className="text-3xl font-bold text-gray-900">
                                        {statistics.totalItems}
                                    </p>
                                </div>
                                <div className="p-3 bg-blue-100 rounded-full">
                                    <svg
                                        className="w-8 h-8 text-blue-600"
                                        fill="none"
                                        stroke="currentColor"
                                        viewBox="0 0 24 24"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            strokeWidth={2}
                                            d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"
                                        />
                                    </svg>
                                </div>
                            </div>
                        </div>

                        <div className="bg-white rounded-lg shadow-md p-6 border-l-4 border-red-500">
                            <div className="flex items-center justify-between">
                                <div>
                                    <p className="text-sm text-gray-600 mb-1">Low Stock</p>
                                    <p className="text-3xl font-bold text-red-600">
                                        {statistics.lowStockItems}
                                    </p>
                                </div>
                                <div className="p-3 bg-red-100 rounded-full">
                                    <svg
                                        className="w-8 h-8 text-red-600"
                                        fill="none"
                                        stroke="currentColor"
                                        viewBox="0 0 24 24"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            strokeWidth={2}
                                            d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"
                                        />
                                    </svg>
                                </div>
                            </div>
                        </div>

                        <div className="bg-white rounded-lg shadow-md p-6 border-l-4 border-yellow-500">
                            <div className="flex items-center justify-between">
                                <div>
                                    <p className="text-sm text-gray-600 mb-1">Expiring Soon</p>
                                    <p className="text-3xl font-bold text-yellow-600">
                                        {statistics.expiringIn7Days}
                                    </p>
                                </div>
                                <div className="p-3 bg-yellow-100 rounded-full">
                                    <svg
                                        className="w-8 h-8 text-yellow-600"
                                        fill="none"
                                        stroke="currentColor"
                                        viewBox="0 0 24 24"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            strokeWidth={2}
                                            d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"
                                        />
                                    </svg>
                                </div>
                            </div>
                        </div>

                        <div className="bg-white rounded-lg shadow-md p-6 border-l-4 border-green-500">
                            <div className="flex items-center justify-between">
                                <div>
                                    <p className="text-sm text-gray-600 mb-1">Total Value</p>
                                    <p className="text-3xl font-bold text-green-600">
                                        ${statistics.totalInventoryValue?.toFixed(2)}
                                    </p>
                                </div>
                                <div className="p-3 bg-green-100 rounded-full">
                                    <svg
                                        className="w-8 h-8 text-green-600"
                                        fill="none"
                                        stroke="currentColor"
                                        viewBox="0 0 24 24"
                                    >
                                        <path
                                            strokeLinecap="round"
                                            strokeLinejoin="round"
                                            strokeWidth={2}
                                            d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8c1.11 0 2.08.402 2.599 1M12 8V7m0 1v8m0 0v1m0-1c-1.11 0-2.08-.402-2.599-1M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
                                        />
                                    </svg>
                                </div>
                            </div>
                        </div>
                    </div>
                )}

                {/* Alerts */}
                {(statistics?.lowStockItems > 0 || statistics?.expiringIn7Days > 0) && (
                    <div className="mb-6 space-y-3">
                        {statistics.lowStockItems > 0 && (
                            <div className="bg-red-50 border-l-4 border-red-500 p-4 rounded-lg">
                                <div className="flex items-center">
                                    <AlertBadge type="critical">
                                        {statistics.lowStockItems} items need reordering
                                    </AlertBadge>
                                    <button
                                        onClick={() => setStatusFilter('low-stock')}
                                        className="ml-auto text-red-600 hover:text-red-800 text-sm font-medium"
                                    >
                                        View Items →
                                    </button>
                                </div>
                            </div>
                        )}
                        {statistics.expiringIn7Days > 0 && (
                            <div className="bg-yellow-50 border-l-4 border-yellow-500 p-4 rounded-lg">
                                <div className="flex items-center">
                                    <AlertBadge type="warning">
                                        {statistics.expiringIn7Days} items expiring within 7 days
                                    </AlertBadge>
                                    <button
                                        onClick={() => setStatusFilter('expiring')}
                                        className="ml-auto text-yellow-600 hover:text-yellow-800 text-sm font-medium"
                                    >
                                        View Items →
                                    </button>
                                </div>
                            </div>
                        )}
                    </div>
                )}

                {/* Monthly Chart */}
                {monthlyData.length > 0 && (
                    <div className="mb-6">
                        <InventoryChart monthlyData={monthlyData} />
                    </div>
                )}

                {/* Filters & Search */}
                <div className="bg-white rounded-lg shadow-md p-6 mb-6">
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                        {/* Search */}
                        <div className="md:col-span-2">
                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Search
                            </label>
                            <div className="relative">
                                <input
                                    type="text"
                                    value={searchTerm}
                                    onChange={(e) => setSearchTerm(e.target.value)}
                                    placeholder="Search ingredients..."
                                    className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                />
                                <svg
                                    className="absolute left-3 top-2.5 w-5 h-5 text-gray-400"
                                    fill="none"
                                    stroke="currentColor"
                                    viewBox="0 0 24 24"
                                >
                                    <path
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                        strokeWidth={2}
                                        d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z"
                                    />
                                </svg>
                            </div>
                        </div>

                        {/* Category Filter */}
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Category
                            </label>
                            <select
                                value={categoryFilter}
                                onChange={(e) => setCategoryFilter(e.target.value)}
                                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                            >
                                <option value="">All Categories</option>
                                {categories.map((cat) => (
                                    <option key={cat} value={cat}>
                                        {cat}
                                    </option>
                                ))}
                            </select>
                        </div>

                        {/* Status Filter */}
                        <div>
                            <label className="block text-sm font-medium text-gray-700 mb-2">
                                Status
                            </label>
                            <select
                                value={statusFilter}
                                onChange={(e) => setStatusFilter(e.target.value)}
                                className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                            >
                                <option value="all">All Items</option>
                                <option value="low-stock">Low Stock</option>
                                <option value="expiring">Expiring Soon</option>
                                <option value="expired">Expired</option>
                            </select>
                        </div>
                    </div>

                    {/* Action Buttons */}
                    <div className="mt-4 flex justify-between items-center">
                        <p className="text-sm text-gray-600">
                            Showing {filteredIngredients.length} of {ingredients.length} items
                        </p>
                        <button
                            onClick={handleAddClick}
                            className="px-6 py-2 bg-gradient-to-r from-blue-600 to-blue-700 text-white rounded-lg hover:from-blue-700 hover:to-blue-800 transition-all shadow-md hover:shadow-lg flex items-center"
                        >
                            <svg
                                className="w-5 h-5 mr-2"
                                fill="none"
                                stroke="currentColor"
                                viewBox="0 0 24 24"
                            >
                                <path
                                    strokeLinecap="round"
                                    strokeLinejoin="round"
                                    strokeWidth={2}
                                    d="M12 6v6m0 0v6m0-6h6m-6 0H6"
                                />
                            </svg>
                            Add Ingredient
                        </button>
                    </div>
                </div>

                {/* Inventory Table */}
                <InventoryTable
                    ingredients={filteredIngredients}
                    onEdit={handleEditClick}
                    onAdjustStock={handleAdjustStockClick}
                    onRecordWaste={handleRecordWasteClick}
                    onDelete={handleDeleteClick}
                />

                {/* Modals */}
                <AddEditIngredientModal
                    isOpen={isAddEditModalOpen}
                    onClose={() => setIsAddEditModalOpen(false)}
                    onSave={handleSaveIngredient}
                    ingredient={selectedIngredient}
                />

                <StockAdjustmentModal
                    isOpen={isStockModalOpen}
                    onClose={() => setIsStockModalOpen(false)}
                    onSave={handleSaveStockAdjustment}
                    ingredient={selectedIngredient}
                />

                <WasteTrackingModal
                    isOpen={isWasteModalOpen}
                    onClose={() => setIsWasteModalOpen(false)}
                    onSave={handleSaveWaste}
                    ingredient={selectedIngredient}
                />
            </div>
        </div>
    );
};

export default InventoryDashboard;
