import React, { useState, useEffect } from 'react';
import { useForm } from 'react-hook-form';

/**
 * AddEditMenuModal Component
 * 
 * Modal for adding new or editing existing menu items.
 * Features form validation, image preview, nutrition info, and dietary tags.
 * 
 * @param {boolean} isOpen - Modal visibility
 * @param {Function} onClose - Close handler
 * @param {Function} onSubmit - Form submit handler
 * @param {Object} initialData - Initial form data (for edit mode)
 * @param {boolean} isLoading - Loading state
 */
const AddEditMenuModal = ({ isOpen, onClose, onSubmit, initialData = null, isLoading = false }) => {
    const isEditMode = !!initialData;
    const [imagePreview, setImagePreview] = useState(initialData?.imageUrl || '');
    const [selectedDietaryTags, setSelectedDietaryTags] = useState(
        initialData?.nutritionInfo?.dietaryTags || []
    );

    const {
        register,
        handleSubmit,
        reset,
        formState: { errors }
    } = useForm({
        defaultValues: initialData || {
            name: '',
            category: 'STARTERS',
            price: '',
            description: '',
            imageUrl: '',
            portionSize: '',
            isAvailable: true
        }
    });

    // Reset form when initialData changes
    useEffect(() => {
        if (initialData) {
            reset(initialData);
            setImagePreview(initialData.imageUrl || '');
            setSelectedDietaryTags(initialData.nutritionInfo?.dietaryTags || []);
        } else {
            reset({
                name: '',
                category: 'STARTERS',
                price: '',
                description: '',
                imageUrl: '',
                portionSize: '',
                isAvailable: true
            });
            setImagePreview('');
            setSelectedDietaryTags([]);
        }
    }, [initialData, reset]);

    const categories = [
        { value: 'STARTERS', label: 'Starters' },
        { value: 'MAIN_COURSE', label: 'Main Course' },
        { value: 'BEVERAGES', label: 'Beverages' },
        { value: 'DESSERTS', label: 'Desserts' }
    ];

    const dietaryTags = [
        'VEGAN',
        'VEGETARIAN',
        'GLUTEN_FREE',
        'DAIRY_FREE',
        'NUT_FREE',
        'LOW_CALORIE',
        'SPICY',
        'HALAL',
        'KOSHER',
        'ORGANIC',
        'SEAFOOD',
        'HIGH_PROTEIN',
        'LOW_CARB',
        'SUGAR_FREE'
    ];

    const handleImageUrlChange = (e) => {
        const url = e.target.value;
        setImagePreview(url);
    };

    const toggleDietaryTag = (tag) => {
        setSelectedDietaryTags((prev) =>
            prev.includes(tag) ? prev.filter((t) => t !== tag) : [...prev, tag]
        );
    };

    const onFormSubmit = (data) => {
        const formData = {
            ...data,
            price: parseFloat(data.price),
            nutritionInfo: {
                calories: data.calories ? parseInt(data.calories) : null,
                protein: data.protein ? parseFloat(data.protein) : null,
                carbohydrates: data.carbohydrates ? parseFloat(data.carbohydrates) : null,
                fat: data.fat ? parseFloat(data.fat) : null,
                allergens: data.allergens ? data.allergens.split(',').map((a) => a.trim()) : [],
                dietaryTags: selectedDietaryTags
            }
        };

        onSubmit(formData);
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
                    <div className="bg-gradient-to-r from-purple-600 to-blue-600 px-6 py-4">
                        <div className="flex items-center justify-between">
                            <h3 className="text-2xl font-bold text-white">
                                {isEditMode ? 'Edit Menu Item' : 'Add New Menu Item'}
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

                    {/* Form */}
                    <form onSubmit={handleSubmit(onFormSubmit)} className="px-6 py-6 max-h-[70vh] overflow-y-auto">
                        {/* Basic Info Section */}
                        <div className="mb-6">
                            <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
                                <span className="w-8 h-8 bg-purple-100 rounded-full flex items-center justify-center mr-2 text-purple-600">1</span>
                                Basic Information
                            </h4>

                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                {/* Name */}
                                <div className="md:col-span-2">
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Item Name <span className="text-red-500">*</span>
                                    </label>
                                    <input
                                        type="text"
                                        {...register('name', {
                                            required: 'Name is required',
                                            minLength: { value: 3, message: 'Name must be at least 3 characters' },
                                            maxLength: { value: 100, message: 'Name must not exceed 100 characters' }
                                        })}
                                        className={`w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent ${errors.name ? 'border-red-500' : 'border-gray-300'
                                            }`}
                                        placeholder="e.g., Margherita Pizza"
                                    />
                                    {errors.name && <p className="mt-1 text-sm text-red-500">{errors.name.message}</p>}
                                </div>

                                {/* Category */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Category <span className="text-red-500">*</span>
                                    </label>
                                    <select
                                        {...register('category', { required: 'Category is required' })}
                                        className={`w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent ${errors.category ? 'border-red-500' : 'border-gray-300'
                                            }`}
                                    >
                                        {categories.map((cat) => (
                                            <option key={cat.value} value={cat.value}>
                                                {cat.label}
                                            </option>
                                        ))}
                                    </select>
                                    {errors.category && <p className="mt-1 text-sm text-red-500">{errors.category.message}</p>}
                                </div>

                                {/* Price */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Price ($) <span className="text-red-500">*</span>
                                    </label>
                                    <input
                                        type="number"
                                        step="0.01"
                                        {...register('price', {
                                            required: 'Price is required',
                                            min: { value: 0.01, message: 'Price must be greater than 0' },
                                            max: { value: 999999.99, message: 'Price too high' }
                                        })}
                                        className={`w-full px-4 py-2 border rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent ${errors.price ? 'border-red-500' : 'border-gray-300'
                                            }`}
                                        placeholder="0.00"
                                    />
                                    {errors.price && <p className="mt-1 text-sm text-red-500">{errors.price.message}</p>}
                                </div>

                                {/* Portion Size */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Portion Size
                                    </label>
                                    <input
                                        type="text"
                                        {...register('portionSize', {
                                            maxLength: { value: 50, message: 'Portion size must not exceed 50 characters' }
                                        })}
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="e.g., 300g, 12 inch"
                                    />
                                    {errors.portionSize && <p className="mt-1 text-sm text-red-500">{errors.portionSize.message}</p>}
                                </div>

                                {/* Availability */}
                                <div className="flex items-center md:col-span-2">
                                    <input
                                        type="checkbox"
                                        {...register('isAvailable')}
                                        className="w-5 h-5 text-purple-600 border-gray-300 rounded focus:ring-purple-500"
                                    />
                                    <label className="ml-2 text-sm font-medium text-gray-700">
                                        Available for order
                                    </label>
                                </div>

                                {/* Description */}
                                <div className="md:col-span-2">
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Description
                                    </label>
                                    <textarea
                                        {...register('description', {
                                            maxLength: { value: 500, message: 'Description must not exceed 500 characters' }
                                        })}
                                        rows="3"
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="Describe the dish..."
                                    ></textarea>
                                    {errors.description && <p className="mt-1 text-sm text-red-500">{errors.description.message}</p>}
                                </div>

                                {/* Image URL */}
                                <div className="md:col-span-2">
                                    <label className="block text-sm font-medium text-gray-700 mb-1">
                                        Image URL
                                    </label>
                                    <input
                                        type="url"
                                        {...register('imageUrl')}
                                        onChange={handleImageUrlChange}
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="https://example.com/image.jpg"
                                    />
                                    {imagePreview && (
                                        <div className="mt-2">
                                            <img
                                                src={imagePreview}
                                                alt="Preview"
                                                className="w-32 h-32 object-cover rounded-lg border-2 border-gray-200"
                                                onError={(e) => {
                                                    e.target.style.display = 'none';
                                                }}
                                            />
                                        </div>
                                    )}
                                </div>
                            </div>
                        </div>

                        {/* Nutrition Info Section */}
                        <div className="mb-6 pt-6 border-t border-gray-200">
                            <h4 className="text-lg font-semibold text-gray-800 mb-4 flex items-center">
                                <span className="w-8 h-8 bg-green-100 rounded-full flex items-center justify-center mr-2 text-green-600">2</span>
                                Nutrition Information
                            </h4>

                            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                                {/* Calories */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Calories</label>
                                    <input
                                        type="number"
                                        {...register('calories')}
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="0"
                                    />
                                </div>

                                {/* Protein */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Protein (g)</label>
                                    <input
                                        type="number"
                                        step="0.1"
                                        {...register('protein')}
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="0.0"
                                    />
                                </div>

                                {/* Carbs */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Carbs (g)</label>
                                    <input
                                        type="number"
                                        step="0.1"
                                        {...register('carbohydrates')}
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="0.0"
                                    />
                                </div>

                                {/* Fat */}
                                <div>
                                    <label className="block text-sm font-medium text-gray-700 mb-1">Fat (g)</label>
                                    <input
                                        type="number"
                                        step="0.1"
                                        {...register('fat')}
                                        className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                        placeholder="0.0"
                                    />
                                </div>
                            </div>

                            {/* Allergens */}
                            <div className="mt-4">
                                <label className="block text-sm font-medium text-gray-700 mb-1">
                                    Allergens (comma-separated)
                                </label>
                                <input
                                    type="text"
                                    {...register('allergens')}
                                    className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-purple-500 focus:border-transparent"
                                    placeholder="e.g., Peanuts, Dairy, Eggs"
                                />
                            </div>

                            {/* Dietary Tags */}
                            <div className="mt-4">
                                <label className="block text-sm font-medium text-gray-700 mb-2">Dietary Tags</label>
                                <div className="flex flex-wrap gap-2">
                                    {dietaryTags.map((tag) => (
                                        <button
                                            key={tag}
                                            type="button"
                                            onClick={() => toggleDietaryTag(tag)}
                                            className={`px-3 py-1 rounded-full text-xs font-medium border transition-colors ${selectedDietaryTags.includes(tag)
                                                    ? 'bg-purple-600 text-white border-purple-600'
                                                    : 'bg-white text-gray-700 border-gray-300 hover:border-purple-600'
                                                }`}
                                        >
                                            {tag.replace(/_/g, ' ')}
                                        </button>
                                    ))}
                                </div>
                            </div>
                        </div>

                        {/* Action Buttons */}
                        <div className="flex gap-3 pt-6 border-t border-gray-200">
                            <button
                                type="button"
                                onClick={onClose}
                                className="flex-1 px-4 py-2 border border-gray-300 rounded-lg text-gray-700 hover:bg-gray-50 transition-colors font-medium"
                                disabled={isLoading}
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                className="flex-1 px-4 py-2 bg-gradient-to-r from-purple-600 to-blue-600 text-white rounded-lg hover:from-purple-700 hover:to-blue-700 transition-colors font-medium disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center"
                                disabled={isLoading}
                            >
                                {isLoading ? (
                                    <>
                                        <svg className="animate-spin -ml-1 mr-2 h-5 w-5 text-white" fill="none" viewBox="0 0 24 24">
                                            <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                                            <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                                        </svg>
                                        Saving...
                                    </>
                                ) : (
                                    <>{isEditMode ? 'Update Item' : 'Create Item'}</>
                                )}
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default AddEditMenuModal;
