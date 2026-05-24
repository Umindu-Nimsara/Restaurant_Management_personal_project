import React, { useState, useEffect } from 'react';

/**
 * AddEditIngredientModal Component
 * 
 * Modal for adding or editing an ingredient.
 * 
 * Props:
 * - isOpen: Boolean to show/hide modal
 * - onClose: Callback when modal is closed
 * - onSave: Callback when form is submitted
 * - ingredient: Ingredient to edit (null for add mode)
 */
const AddEditIngredientModal = ({ isOpen, onClose, onSave, ingredient }) => {
    const [formData, setFormData] = useState({
        name: '',
        quantity: '',
        unit: 'KG',
        minimumLevel: '',
        expiryDate: '',
        category: '',
        supplier: '',
        costPerUnit: '',
        storageLocation: '',
        notes: '',
    });

    const [errors, setErrors] = useState({});

    // Populate form when editing
    useEffect(() => {
        if (ingredient) {
            setFormData({
                name: ingredient.name || '',
                quantity: ingredient.quantity || '',
                unit: ingredient.unit || 'KG',
                minimumLevel: ingredient.minimumLevel || '',
                expiryDate: ingredient.expiryDate || '',
                category: ingredient.category || '',
                supplier: ingredient.supplier || '',
                costPerUnit: ingredient.costPerUnit || '',
                storageLocation: ingredient.storageLocation || '',
                notes: ingredient.notes || '',
            });
        } else {
            // Reset form for add mode
            setFormData({
                name: '',
                quantity: '',
                unit: 'KG',
                minimumLevel: '',
                expiryDate: '',
                category: '',
                supplier: '',
                costPerUnit: '',
                storageLocation: '',
                notes: '',
            });
        }
        setErrors({});
    }, [ingredient, isOpen]);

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

        if (!formData.name.trim()) {
            newErrors.name = 'Name is required';
        }
        if (!formData.quantity || formData.quantity < 0) {
            newErrors.quantity = 'Valid quantity is required';
        }
        if (!formData.minimumLevel || formData.minimumLevel < 0) {
            newErrors.minimumLevel = 'Valid minimum level is required';
        }

        setErrors(newErrors);
        return Object.keys(newErrors).length === 0;
    };

    const handleSubmit = (e) => {
        e.preventDefault();

        if (!validate()) {
            return;
        }

        // Convert numeric fields
        const dataToSave = {
            ...formData,
            quantity: parseFloat(formData.quantity),
            minimumLevel: parseFloat(formData.minimumLevel),
            costPerUnit: formData.costPerUnit ? parseFloat(formData.costPerUnit) : null,
            expiryDate: formData.expiryDate || null,
        };

        onSave(dataToSave);
    };

    if (!isOpen) return null;

    return (
        <div className="fixed inset-0 z-50 overflow-y-auto">
            <div className="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0">
                {/* Background overlay */}
                <div
                    className="fixed inset-0 transition-opacity bg-gray-500 bg-opacity-75"
                    onClick={onClose}
                ></div>

                {/* Modal panel */}
                <div className="inline-block align-bottom bg-white rounded-lg text-left overflow-hidden shadow-xl transform transition-all sm:my-8 sm:align-middle sm:max-w-2xl sm:w-full">
                    {/* Header */}
                    <div className="bg-gradient-to-r from-blue-600 to-blue-700 px-6 py-4">
                        <div className="flex items-center justify-between">
                            <h3 className="text-xl font-semibold text-white">
                                {ingredient ? 'Edit Ingredient' : 'Add New Ingredient'}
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

                    {/* Form */}
                    <form onSubmit={handleSubmit} className="px-6 py-6">
                        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                            {/* Name */}
                            <div className="md:col-span-2">
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Ingredient Name *
                                </label>
                                <input
                                    type="text"
                                    name="name"
                                    value={formData.name}
                                    onChange={handleChange}
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 ${errors.name ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder="e.g., Chicken Breast"
                                />
                                {errors.name && (
                                    <p className="mt-1 text-sm text-red-600">{errors.name}</p>
                                )}
                            </div>

                            {/* Quantity */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Quantity *
                                </label>
                                <input
                                    type="number"
                                    name="quantity"
                                    value={formData.quantity}
                                    onChange={handleChange}
                                    step="0.01"
                                    min="0"
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 ${errors.quantity ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder="10.5"
                                />
                                {errors.quantity && (
                                    <p className="mt-1 text-sm text-red-600">{errors.quantity}</p>
                                )}
                            </div>

                            {/* Unit */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Unit *
                                </label>
                                <select
                                    name="unit"
                                    value={formData.unit}
                                    onChange={handleChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                >
                                    <option value="KG">Kilogram (kg)</option>
                                    <option value="G">Gram (g)</option>
                                    <option value="L">Liter (L)</option>
                                    <option value="ML">Milliliter (mL)</option>
                                    <option value="PIECES">Pieces (pcs)</option>
                                </select>
                            </div>

                            {/* Minimum Level */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Minimum Level *
                                </label>
                                <input
                                    type="number"
                                    name="minimumLevel"
                                    value={formData.minimumLevel}
                                    onChange={handleChange}
                                    step="0.01"
                                    min="0"
                                    className={`w-full px-3 py-2 border rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 ${errors.minimumLevel ? 'border-red-500' : 'border-gray-300'
                                        }`}
                                    placeholder="5.0"
                                />
                                {errors.minimumLevel && (
                                    <p className="mt-1 text-sm text-red-600">{errors.minimumLevel}</p>
                                )}
                            </div>

                            {/* Expiry Date */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Expiry Date
                                </label>
                                <input
                                    type="date"
                                    name="expiryDate"
                                    value={formData.expiryDate}
                                    onChange={handleChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                />
                            </div>

                            {/* Category */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Category
                                </label>
                                <input
                                    type="text"
                                    name="category"
                                    value={formData.category}
                                    onChange={handleChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="e.g., Meat, Vegetables"
                                />
                            </div>

                            {/* Supplier */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Supplier
                                </label>
                                <input
                                    type="text"
                                    name="supplier"
                                    value={formData.supplier}
                                    onChange={handleChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="e.g., Fresh Farms Inc"
                                />
                            </div>

                            {/* Cost Per Unit */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Cost Per Unit ($)
                                </label>
                                <input
                                    type="number"
                                    name="costPerUnit"
                                    value={formData.costPerUnit}
                                    onChange={handleChange}
                                    step="0.01"
                                    min="0"
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="8.50"
                                />
                            </div>

                            {/* Storage Location */}
                            <div>
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Storage Location
                                </label>
                                <input
                                    type="text"
                                    name="storageLocation"
                                    value={formData.storageLocation}
                                    onChange={handleChange}
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="e.g., Freezer A"
                                />
                            </div>

                            {/* Notes */}
                            <div className="md:col-span-2">
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Notes
                                </label>
                                <textarea
                                    name="notes"
                                    value={formData.notes}
                                    onChange={handleChange}
                                    rows="3"
                                    className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500"
                                    placeholder="Additional notes..."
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
                                className="px-6 py-2 bg-gradient-to-r from-blue-600 to-blue-700 text-white rounded-lg hover:from-blue-700 hover:to-blue-800 transition-all shadow-md hover:shadow-lg"
                            >
                                {ingredient ? 'Update Ingredient' : 'Add Ingredient'}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default AddEditIngredientModal;
