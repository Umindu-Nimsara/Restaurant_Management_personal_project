import React, { useState, useEffect } from 'react';

/**
 * WasteTrackingModal Component
 * 
 * Modal for recording ingredient waste.
 * 
 * Props:
 * - isOpen: Boolean to show/hide modal
 * - onClose: Callback when modal is closed
 * - onSave: Callback when form is submitted
 * - ingredient: Ingredient to record waste for
 */
const WasteTrackingModal = ({ isOpen, onClose, onSave, ingredient }) => {
    const [formData, setFormData] = useState({
        type: 'SPOILAGE',
        quantity: '',
        reason: '',
        reportedBy: '',
        notes: '',
    });

    const [errors, setErrors] = useState({});

    useEffect(() => {
        if (isOpen) {
            // Reset form when modal opens
            setFormData({
                type: 'SPOILAGE',
                quantity: '',
                reason: '',
                reportedBy: localStorage.getItem('username') || '',
                notes: '',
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
        if (parseFloat(formData.quantity) > ingredient?.quantity) {
            newErrors.quantity = 'Waste quantity exceeds current stock';
        }
        if (!formData.reason.trim()) {
            newErrors.reason = 'Reason is required';
        }
        if (!formData.reportedBy.trim()) {
            newErrors.reportedBy = 'Reported by is required';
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
            ingredientId: ingredient.id,
            type: formData.type,
            quantity: parseFloat(formData.quantity),
            reason: formData.reason,
            reportedBy: formData.reportedBy,
            notes: formData.notes || null,
        };

        onSave(dataToSave);
    };

    // Calculate waste cost
    const calculateWasteCost = () => {
        if (!formData.quantity || !ingredient?.costPerUnit) return 0;
        return parseFloat(formData.quantity) * ingredient.costPerUnit;
    };

    if (!isOpen || !ingredient) return null;

    const wasteCost = calculateWasteCost();

    // Waste type descriptions
    const wasteTypes = [
        { value: 'SPOILAGE', label: 'Spoilage', icon: '🦠', description: 'Item spoiled or expired' },
        { value: 'DAMAGE', label: 'Damage', icon: '💔', description: 'Damaged during handling' },
        { value: 'SPILLAGE', label: 'Spillage', icon: '💧', description: 'Spilled or dropped' },
        { value: 'OVER_PREP', label: 'Over Prep', icon: '📊', description: 'Over-preparation' },
        { value: 'QUALITY', label: 'Quality', icon: '⚠️', description: 'Quality issues' },
        { value: 'OTHER', label: 'Other', icon: '❓', description: 'Other reasons' },
    ];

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
                    <div className="bg-gradient-to-r from-yellow-600 to-amber-600 px-6 py-4">
                        <div className="flex items-center justify-between">
                            <h3 className="text-xl font-semibold text-white flex items-center">
                                <svg className="w-6 h-6 mr-2" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                                </svg>
                                Record Waste
                            </h3>
                            <button
                                onClick={onClose}
                                className="text-white hover:text-gray-200 transition-colors"
                            >
                                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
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
                                <p className="text-sm text-gray-600">Available Stock</p>
                                <p className="text-lg font-semibold text-gray-900">
                                    {ingredient.quantity} {ingredient.unit}
                                </p>
                            </div>
                        </div>
                    </div>

                    {/* Form */}
                    <form onSubmit={handleSubmit} className="px-6 py-6">
                        <div className="space-y-4">
                            {/* Waste Type */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-2">
                                    Waste Type *
                                </label>
                                <div className="grid grid-cols-2 gap-2">
                                    {wasteTypes.map((type) => (
                                        <button
                                            key={type.value}
                                            type="button"
                                            onClick={() => setFormData({ ...formData, type: type.value })}
                                            className={`px-3 py-2 rounded-lg border-2 text-left transition-all ${formData.type === type.value
                                                    ? 'border-yellow-500 bg-yellow-50 font-semibold'
                                                    : 'border-gray-300 hover:border-yellow-300'
                                                }`}
                                        >
                                            <div className="flex items-center">
                                                <span className="text-2xl mr-2">{type.icon}</span>
                                                <div>
                                                    <div className="text-sm font-medium">{type.label}</div>
                                                    <div className="text-xs text-gray-500">{type.description}</div>
                                                </div>
                                            </div>
                                        </button>
                                    ))}
                                </div>
                            </div>

                            {/* Quantity */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Quantity Wasted ({ingredient.unit}) *
                                </label>
                                <input
                                    type="number"
                                    name="quantity"
                                    value={formData.quantity}
                                    onChange={handleChange}
                                    step="0.01"
                                    min="0.01"
                                    max={ingredient.quantity}
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-yellow-500 ${errors.quantity ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder={`Max: ${ingredient.quantity}`}
                                />
                                {errors.quantity && (
                                    <p className="mt-1 text-sm text-red-600">{errors.quantity}</p>
                                )}
                            </div>

                            {/* Waste Cost Preview */}
                            {formData.quantity && ingredient.costPerUnit && (
                                <div className="p-4 bg-red-50 border border-red-200 rounded-lg">
                                    <div className="flex items-center justify-between">
                                        <span className="text-sm font-medium text-red-900">
                                            Waste Cost:
                                        </span>
                                        <span className="text-lg font-bold text-red-600">
                                            ${wasteCost.toFixed(2)}
                                        </span>
                                    </div>
                                    <p className="mt-1 text-xs text-red-600">
                                        {formData.quantity} {ingredient.unit} × ${ingredient.costPerUnit} per {ingredient.unit}
                                    </p>
                                </div>
                            )}

                            {/* Reason */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Reason *
                                </label>
                                <input
                                    type="text"
                                    name="reason"
                                    value={formData.reason}
                                    onChange={handleChange}
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-yellow-500 ${errors.reason ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder="e.g., Item expired, Dropped during prep"
                                />
                                {errors.reason && (
                                    <p className="mt-1 text-sm text-red-600">{errors.reason}</p>
                                )}
                            </div>

                            {/* Reported By */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Reported By *
                                </label>
                                <input
                                    type="text"
                                    name="reportedBy"
                                    value={formData.reportedBy}
                                    onChange={handleChange}
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-yellow-500 ${errors.reportedBy ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder="Your name"
                                />
                                {errors.reportedBy && (
                                    <p className="mt-1 text-sm text-red-600">{errors.reportedBy}</p>
                                )}
                            </div>

                            {/* Notes */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Additional Notes
                                </label>
                                <textarea
                                    name="notes"
                                    value={formData.notes}
                                    onChange={handleChange}
                                    rows="2"
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-yellow-500 focus:border-yellow-500"
                                    placeholder="Any additional information..."
                                ></textarea>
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
                                className="px-6 py-2 bg-gradient-to-r from-yellow-600 to-amber-600 text-white rounded-lg hover:from-yellow-700 hover:to-amber-700 transition-all shadow-md hover:shadow-lg"
                            >
                                Record Waste
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default WasteTrackingModal;
