import React from 'react';
import { useAuth } from '../context/AuthContext';

/**
 * MenuItemCard Component
 * 
 * Displays a single menu item in a card format.
 * Shows image, name, price, category, availability, and action buttons.
 * 
 * @param {Object} item - Menu item data
 * @param {Function} onEdit - Edit handler
 * @param {Function} onDelete - Delete handler
 * @param {Function} onToggleAvailability - Availability toggle handler
 * @param {Function} onViewDetails - View details handler
 */
const MenuItemCard = ({ item, onEdit, onDelete, onToggleAvailability, onViewDetails }) => {
    const { hasAnyRole } = useAuth();
    const canEdit = hasAnyRole(['ADMIN', 'CHEF']);
    const canDelete = hasAnyRole(['ADMIN']);

    const categoryColors = {
        STARTERS: 'bg-green-100 text-green-800',
        MAIN_COURSE: 'bg-blue-100 text-blue-800',
        BEVERAGES: 'bg-purple-100 text-purple-800',
        DESSERTS: 'bg-pink-100 text-pink-800'
    };

    const getCategoryColor = (category) => categoryColors[category] || 'bg-gray-100 text-gray-800';

    const dietaryTagColors = {
        VEGAN: 'bg-green-50 text-green-700 border-green-200',
        VEGETARIAN: 'bg-green-50 text-green-600 border-green-200',
        GLUTEN_FREE: 'bg-amber-50 text-amber-700 border-amber-200',
        DAIRY_FREE: 'bg-blue-50 text-blue-700 border-blue-200',
        HALAL: 'bg-emerald-50 text-emerald-700 border-emerald-200',
        SPICY: 'bg-red-50 text-red-700 border-red-200'
    };

    const getDietaryTagColor = (tag) => dietaryTagColors[tag] || 'bg-gray-50 text-gray-600 border-gray-200';

    return (
        <div className="bg-white rounded-xl shadow-md overflow-hidden hover:shadow-xl transition-shadow duration-300">
            {/* Image */}
            <div className="relative h-48 bg-gradient-to-br from-purple-100 to-blue-100 overflow-hidden">
                {item.imageUrl ? (
                    <img
                        src={item.imageUrl}
                        alt={item.name}
                        className="w-full h-full object-cover"
                        onError={(e) => {
                            e.target.style.display = 'none';
                            e.target.parentElement.classList.add('flex', 'items-center', 'justify-center');
                            e.target.parentElement.innerHTML = `
                <div class="text-6xl text-purple-300">🍽️</div>
              `;
                        }}
                    />
                ) : (
                    <div className="w-full h-full flex items-center justify-center">
                        <span className="text-6xl">🍽️</span>
                    </div>
                )}

                {/* Availability Badge */}
                <div className="absolute top-3 right-3">
                    <span
                        className={`px-3 py-1 rounded-full text-xs font-semibold ${item.isAvailable
                                ? 'bg-green-500 text-white'
                                : 'bg-red-500 text-white'
                            }`}
                    >
                        {item.isAvailable ? 'Available' : 'Out of Stock'}
                    </span>
                </div>

                {/* Category Badge */}
                <div className="absolute top-3 left-3">
                    <span className={`px-3 py-1 rounded-full text-xs font-semibold ${getCategoryColor(item.category)}`}>
                        {item.categoryDisplayName || item.category}
                    </span>
                </div>
            </div>

            {/* Content */}
            <div className="p-5">
                {/* Name and Price */}
                <div className="flex justify-between items-start mb-3">
                    <h3 className="text-xl font-bold text-gray-800 flex-1 mr-2">{item.name}</h3>
                    <p className="text-2xl font-bold text-purple-600">${item.price.toFixed(2)}</p>
                </div>

                {/* Description */}
                {item.description && (
                    <p className="text-gray-600 text-sm mb-3 line-clamp-2">
                        {item.description}
                    </p>
                )}

                {/* Portion Size */}
                {item.portionSize && (
                    <div className="flex items-center text-sm text-gray-500 mb-3">
                        <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 6h18M3 12h18M3 18h18" />
                        </svg>
                        <span>{item.portionSize}</span>
                    </div>
                )}

                {/* Nutrition Info - Dietary Tags */}
                {item.nutritionInfo?.dietaryTags && item.nutritionInfo.dietaryTags.length > 0 && (
                    <div className="flex flex-wrap gap-1 mb-3">
                        {item.nutritionInfo.dietaryTags.slice(0, 3).map((tag) => (
                            <span
                                key={tag}
                                className={`px-2 py-0.5 rounded text-xs border ${getDietaryTagColor(tag)}`}
                            >
                                {tag.replace(/_/g, ' ')}
                            </span>
                        ))}
                        {item.nutritionInfo.dietaryTags.length > 3 && (
                            <span className="px-2 py-0.5 rounded text-xs bg-gray-50 text-gray-600 border border-gray-200">
                                +{item.nutritionInfo.dietaryTags.length - 3} more
                            </span>
                        )}
                    </div>
                )}

                {/* Calories */}
                {item.nutritionInfo?.calories && (
                    <div className="flex items-center text-sm text-gray-600 mb-4">
                        <svg className="w-4 h-4 mr-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
                        </svg>
                        <span>{item.nutritionInfo.calories} cal</span>
                    </div>
                )}

                {/* Actions */}
                <div className="flex gap-2 pt-3 border-t border-gray-100">
                    {/* View Details */}
                    <button
                        onClick={() => onViewDetails(item)}
                        className="flex-1 px-3 py-2 bg-gray-100 hover:bg-gray-200 text-gray-700 rounded-lg text-sm font-medium transition-colors"
                    >
                        View Details
                    </button>

                    {/* Toggle Availability (CHEF, ADMIN) */}
                    {canEdit && (
                        <button
                            onClick={() => onToggleAvailability(item.id)}
                            className={`px-3 py-2 rounded-lg text-sm font-medium transition-colors ${item.isAvailable
                                    ? 'bg-orange-100 hover:bg-orange-200 text-orange-700'
                                    : 'bg-green-100 hover:bg-green-200 text-green-700'
                                }`}
                            title={item.isAvailable ? 'Mark Unavailable' : 'Mark Available'}
                        >
                            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                {item.isAvailable ? (
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
                                ) : (
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 13l4 4L19 7" />
                                )}
                            </svg>
                        </button>
                    )}

                    {/* Edit (CHEF, ADMIN) */}
                    {canEdit && (
                        <button
                            onClick={() => onEdit(item)}
                            className="px-3 py-2 bg-blue-100 hover:bg-blue-200 text-blue-700 rounded-lg text-sm font-medium transition-colors"
                            title="Edit"
                        >
                            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z" />
                            </svg>
                        </button>
                    )}

                    {/* Delete (ADMIN only) */}
                    {canDelete && (
                        <button
                            onClick={() => onDelete(item)}
                            className="px-3 py-2 bg-red-100 hover:bg-red-200 text-red-700 rounded-lg text-sm font-medium transition-colors"
                            title="Delete"
                        >
                            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                            </svg>
                        </button>
                    )}
                </div>
            </div>
        </div>
    );
};

export default MenuItemCard;
