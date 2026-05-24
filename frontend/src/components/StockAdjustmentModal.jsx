import React, { useState, useEffect } from 'react';

/**
 * StockAdjustmentModal Component
 * 
 * Modal for adjusting stock quantity (add, remove, or correct).
 * 
 * Props:
 * - isOpen: Boolean to show/hide modal
 * - onClose: Callback when modal is closed
 * - onSave: Callback when form is submitted
 * - ingredient: Ingredient to adjust
 */
const StockAdjustmentModal = ({ isOpen, onClose, onSave, ingredient }) => {
    const [formData, setFormData] = useState({
        type: 'ADDITION',
        quantity: '',
        reason: '',
        adjustedBy: '',
    });

    const [errors, setErrors] = useState({});

    useEffect(() => {
        if (isOpen) {
            // Reset form when modal opens
            setFormData({
                type: 'ADDITION',
                quantity: '',
                reason: '',
                adjustedBy: localStorage.getItem('username') || '',
            });
            setErrors({});
        }
    }, [isOpen]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData((prev) => ({
            ...prev,
            [name]: value,
        }));
        // Clear error for this field
        if (errors[name]) {
            setErrors((prev) => ({
                ...prev,
                [name]: '',
            }));
        }
    };

    const validate = () => {
        const newErrors = {};

        if (!formData.quantity || parseFloat(formData.quantity) <= 0) {
            newErrors.quantity = 'Quantity must be greater than 0';
        }
        if (!formData.adjustedBy.trim()) {
            newErrors.adjustedBy = 'Adjusted by is required';
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleSubmit = (e) => {
        e.preventDefault();

        if (!validate()) {
            return;
        }

        const dataToSave = {
            ...formData,
            quantity: parseFloat(formData.quantity),
        };

        onSave(ingredient.id, dataToSave);
    };

    // Calculate new quantity
    const calculateNewQuantity = () => {
        if (!formData.quantity) return ingredient?.quantity;

        const qty = parseFloat(formData.quantity);
        const current = ingredient?.quantity || 0;

        if (formData.type === 'ADDITION') {
            return current + qty;
        } else if (formData.type === 'REMOVAL') {
            return Math.max(0, current - qty);
        } else {
            return qty;
        }
    };

    if (!isOpen || !ingredient) return null;

    const newQuantity = calculateNewQuantity();

    return (
        <div className="fixed inset-0 z-50 overflow-y-auto">
            <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0">
                {/* Background overlay */}
                <div
                    className="fixed inset-0 transition-opacity bg-gray-500 bg-opacity-75"
                    onClick={onClose}
                ></div>

                {/* Modal panel */}
                <div className="inline-block align-bottom bg-white rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-lg sm:w-full">
                    {/* Header */}
                    <div className="bg-gradient-to-r from-green-600 to-green-700 px-6 py-4">
                        <div className="flex items-center justify-between">
                            <h3 className="text-xl font-semibold text-white">
                                Adjust Stock
                            </h3>
                            <button
                                onClick={onClose}
                                className="text-white hover:text-gray-200 transition-colors"
                            >
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path
                                        strokeLinecap="round"
                                        strokeLinejoin="round"
                                        strokeWidth={2}
                                        d="M6 18L18 6M6 6l12 12"
                                    />
                                </svg>
                            </button>
                        </div>
                    </div>

                    {/* Current Stock Info */}
                    <div className="px-6 py-4 bg-gray-50 border-b border-gray-200">
                        <div className="flex items-center justify-between">
                            <div>
                                <p className="text-sm text-gray-600">Ingredient</p>
                                <p className="text-lg font-semibold text-gray-900">{ingredient.name}</p>
                            </div>
                            <div className="text-right">
                                <p className="text-sm text-gray-600">Current Stock</p>
                                <p className="text-lg font-semibold text-gray-900">
                                    {ingredient.quantity} {ingredient.unit}
                                </p>
                            </div>
                        </div>
                    </div>

                    {/* Form */}
                    <form onSubmit={handleSubmit} className="px-6 py-6">
                        <div className="space-y-4">
                            {/* Adjustment Type */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">
                                    Adjustment Type *
                                </label>
                                <div className="grid grid-cols-3 gap-3">
                                    <button
                                        type="button"
                                        onClick={() => setFormData({ ...formData, type: 'ADDITION' })}
                                        className={`px-4 py-2 rounded-lg border-2 transition-all ${formData.type === 'ADDITION'
                                                ? 'border-green-500 bg-green-50 text-green-700 font-semibold'
                                                : 'border-gray-300 text-gray-700 hover:border-green-300'
                                            }`}
                                    >
                                        <svg className="w-5 h-5 mx-auto mb-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
                                        </svg>
                                        Add
                                    </button>
                                    <button
                                        type="button"
                                        onClick={() => setFormData({ ...formData, type: 'REMOVAL' })}
                                        className={`px-4 py-2 rounded-lg border-2 transition-all ${formData.type === 'REMOVAL'
                                                ? 'border-red-500 bg-red-50 text-red-700 font-semibold'
                                                : 'border-gray-300 text-gray-700 hover:border-red-300'
                                            }`}
                                    >
                                        <svg className="w-5 h-5 mx-auto mb-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M20 12H4" />
                                        </svg>
                                        Remove
                                    </button>
                                    <button
                                        type="button"
                                        onClick={() => setFormData({ ...formData, type: 'CORRECTION' })}
                                        className={`px-4 py-2 rounded-lg border-2 transition-all ${formData.type === 'CORRECTION'
                                                ? 'border-blue-500 bg-blue-50 text-blue-700 font-semibold'
                                                : 'border-gray-300 text-gray-700 hover:border-blue-300'
                                            }`}
                                    >
                                        <svg className="w-5 h-5 mx-auto mb-1" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6V4m0 2a2 2 0 100 4m0-4a2 2 0 110 4m-6 8a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4m6 6v10m6-2a2 2 0 100-4m0 4a2 2 0 110-4m0 4v2m0-6V4" />
                                        </svg>
                                        Correct
                                    </button>
                                </div>
                            </div>

                            {/* Quantity */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Quantity ({ingredient.unit}) *
                                </label>
                                <input
                                    type="number"
                                    name="quantity"
                                    value={formData.quantity}
                                    onChange={handleChange}
                                    step="0.01"
                                    min="0.01"
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-green-500 focus:border-green-500 ${errors.quantity ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder={
                                        formData.type === 'CORRECTION'
                                            ? `New total (current: ${ingredient.quantity})`
                                            : 'Enter amount'
                                    }
                                />
                                {errors.quantity && (
                                    <p className="mt-1 text-sm text-red-600">{errors.quantity}</p>
                                )}
                            </div>

                            {/* New Quantity Preview */}
                            {formData.quantity && (
                                <div className="p-4 bg-blue-50 border border-blue-200 rounded-lg">
                                    <div className="flex items-center justify-between">
                                        <span className="text-sm font-medium text-blue-900">
                                            New Stock Level:
                                        </span>
                                        <span className="text-lg font-bold text-blue-600">
                                            {newQuantity.toFixed(2)} {ingredient.unit}
                                        </span>
                                    </div>
                                    {newQuantity < ingredient.minimumLevel && (
                                        <p className="mt-2 text-xs text-red-600 flex items-center">
                                            <svg className="w-4 h-4 mr-1" fill="currentColor" viewBox="0 0 20 20">
                                                <path fillRule="evenodd" d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z" clipRule="evenodd" />
                                            </svg>
                                            Warning: Below minimum level ({ingredient.minimumLevel} {ingredient.unit})
                                        </p>
                                    )}
                                </div>
                            )}

                            {/* Reason */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Reason
                                </label>
                                <input
                                    type="text"
                                    name="reason"
                                    value={formData.reason}
                                    onChange={handleChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-green-500 focus:border-green-500"
                                    placeholder="e.g., Received delivery, Used for cooking"
                                />
                            </div>

                            {/* Adjusted By */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Adjusted By *
                                </label>
                                <input
                                    type="text"
                                    name="adjustedBy"
                                    value={formData.adjustedBy}
                                    onChange={handleChange}
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-green-500 focus:border-green-500 ${errors.adjustedBy ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder="Your name"
                                />
                                {errors.adjustedBy && (
                                    <p className="mt-1 text-sm text-red-600">{errors.adjustedBy}</p>
                                )}
                            </div>
                        </div>

                        {/* Footer */}
                        <div className="mt-6 flex justify-end space-x-3">
                            <button
                                type="button"
                                onClick={onClose}
                                className="px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition-colors"
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                className="px-6 py-2 bg-gradient-to-r from-green-600 to-green-700 text-white rounded-lg hover:from-green-700 hover:to-green-800 transition-all shadow-md hover:shadow-lg"
                            >
                                Adjust Stock
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default StockAdjustmentModal;
