import React from 'react';
import AlertBadge from './AlertBadge';

/**
 * InventoryTable Component
 * 
 * Displays inventory items in a table with color-coded rows and quick actions.
 * 
 * Props:
 * - ingredients: Array of ingredients
 * - onEdit: Callback when edit is clicked
 * - onAdjustStock: Callback when adjust stock is clicked
 * - onRecordWaste: Callback when record waste is clicked
 * - onDelete: Callback when delete is clicked
 */
const InventoryTable = ({
    ingredients,
    onEdit,
    onAdjustStock,
    onRecordWaste,
    onDelete,
}) => {
    // Get row background color based on status
    const getRowClassName = (ingredient) => {
        if (ingredient.isExpired) {
            return 'bg-red-50 hover:bg-red-100';
        }
        if (ingredient.isLowStock && ingredient.isExpiringSoon) {
            return 'bg-orange-50 hover:bg-orange-100';
        }
        if (ingredient.isLowStock) {
            return 'bg-red-50 hover:bg-red-100';
        }
        if (ingredient.isExpiringSoon) {
            return 'bg-yellow-50 hover:bg-yellow-100';
        }
        return 'bg-white hover:bg-gray-50';
    };

    // Format date
    const formatDate = (dateString) => {
        if (!dateString) return 'N/A';
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
        });
    };

    // Get status badge
    const getStatusBadges = (ingredient) => {
        const badges = [];

        if (ingredient.isExpired) {
            badges.push(
                <AlertBadge key="expired" type="critical" size="sm">
                    Expired
                </AlertBadge>
            );
        } else if (ingredient.isExpiringSoon) {
            badges.push(
                <AlertBadge key="expiring" type="warning" size="sm">
                    Expiring Soon ({ingredient.daysUntilExpiry}d)
                </AlertBadge>
            );
        }

        if (ingredient.isLowStock) {
            badges.push(
                <AlertBadge key="low-stock" type="critical" size="sm">
                    Low Stock
                </AlertBadge>
            );
        }

        return badges;
    };

    return (
        <div className="overflow-x-auto shadow-md rounded-lg">
            <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gradient-to-r from-blue-600 to-blue-700">
                    <tr>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Ingredient
                        </th>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Category
                        </th>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Quantity
                        </th>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Min Level
                        </th>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Expiry Date
                        </th>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Status
                        </th>
                        <th className="px-6 py-4 text-left text-xs font-semibold text-white uppercase tracking-wider">
                            Actions
                        </th>
                    </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                    {ingredients.length === 0 ? (
                        <tr>
                            <td
                                colSpan="7"
                                className="px-6 py-8 text-center text-gray-500 text-sm"
                            >
                                <div className="flex flex-col items-center">
                                    <svg
                                        className="w-16 h-16 text-gray-300 mb-4"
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
                                    <p className="text-lg font-medium">No ingredients found</p>
                                    <p className="text-sm text-gray-400">
                                        Add your first ingredient to get started
                                    </p>
                                </div>
                            </td>
                        </tr>
                    ) : (
                        ingredients.map((ingredient) => (
                            <tr
                                key={ingredient.id}
                                className={`${getRowClassName(ingredient)} transition-colors duration-150`}
                            >
                                <td className="px-6 py-4 whitespace-nowrap">
                                    <div className="flex items-center">
                                        <div>
                                            <div className="text-sm font-medium text-gray-900">
                                                {ingredient.name}
                                            </div>
                                            {ingredient.supplier && (
                                                <div className="text-xs text-gray-500">
                                                    {ingredient.supplier}
                                                </div>
                                            )}
                                        </div>
                                    </div>
                                </td>
                                <td className="px-6 py-4 whitespace-nowrap">
                                    <span className="px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full bg-gray-100 text-gray-800">
                                        {ingredient.category || 'Uncategorized'}
                                    </span>
                                </td>
                                <td className="px-6 py-4 whitespace-nowrap">
                                    <div className="text-sm text-gray-900 font-medium">
                                        {ingredient.quantity} {ingredient.unit}
                                    </div>
                                    {ingredient.costPerUnit && (
                                        <div className="text-xs text-gray-500">
                                            ${ingredient.totalValue?.toFixed(2)}
                                        </div>
                                    )}
                                </td>
                                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                    {ingredient.minimumLevel} {ingredient.unit}
                                </td>
                                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                                    {formatDate(ingredient.expiryDate)}
                                </td>
                                <td className="px-6 py-4 whitespace-nowrap">
                                    <div className="flex flex-wrap gap-1">
                                        {getStatusBadges(ingredient)}
                                    </div>
                                </td>
                                <td className="px-6 py-4 whitespace-nowrap text-sm font-medium">
                                    <div className="flex space-x-2">
                                        <button
                                            onClick={() => onEdit(ingredient)}
                                            className="text-blue-600 hover:text-blue-900 transition-colors"
                                            title="Edit"
                                        >
                                            <svg
                                                className="w-5 h-5"
                                                fill="none"
                                                stroke="currentColor"
                                                viewBox="0 0 24 24"
                                            >
                                                <path
                                                    strokeLinecap="round"
                                                    strokeLinejoin="round"
                                                    strokeWidth={2}
                                                    d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
                                                />
                                            </svg>
                                        </button>
                                        <button
                                            onClick={() => onAdjustStock(ingredient)}
                                            className="text-green-600 hover:text-green-900 transition-colors"
                                            title="Adjust Stock"
                                        >
                                            <svg
                                                className="w-5 h-5"
                                                fill="none"
                                                stroke="currentColor"
                                                viewBox="0 0 24 24"
                                            >
                                                <path
                                                    strokeLinecap="round"
                                                    strokeLinejoin="round"
                                                    strokeWidth={2}
                                                    d="M7 16V4m0 0L3 8m4-4l4 4m6 0v12m0 0l4-4m-4 4l-4-4"
                                                />
                                            </svg>
                                        </button>
                                        <button
                                            onClick={() => onRecordWaste(ingredient)}
                                            className="text-yellow-600 hover:text-yellow-900 transition-colors"
                                            title="Record Waste"
                                        >
                                            <svg
                                                className="w-5 h-5"
                                                fill="none"
                                                stroke="currentColor"
                                                viewBox="0 0 24 24"
                                            >
                                                <path
                                                    strokeLinecap="round"
                                                    strokeLinejoin="round"
                                                    strokeWidth={2}
                                                    d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                                                />
                                            </svg>
                                        </button>
                                        <button
                                            onClick={() => onDelete(ingredient)}
                                            className="text-red-600 hover:text-red-900 transition-colors"
                                            title="Delete"
                                        >
                                            <svg
                                                className="w-5 h-5"
                                                fill="none"
                                                stroke="currentColor"
                                                viewBox="0 0 24 24"
                                            >
                                                <path
                                                    strokeLinecap="round"
                                                    strokeLinejoin="round"
                                                    strokeWidth={2}
                                                    d="M6 18L18 6M6 6l12 12"
                                                />
                                            </svg>
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        ))
                    )}
                </tbody>
            </table>
        </div>
    );
};

export default InventoryTable;
