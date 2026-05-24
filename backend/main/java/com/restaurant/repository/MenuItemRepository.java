package com.restaurant.repository;

import com.restaurant.model.MenuItem;
import com.restaurant.model.MenuCategory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Menu Item Repository
 * 
 * MongoDB repository for MenuItem entity with custom query methods.
 * Provides CRUD operations and custom search/filter queries.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface MenuItemRepository extends MongoRepository<MenuItem, String> {

    /**
     * Find all menu items by category
     * 
     * @param category The menu category to filter by
     * @return List of menu items in the specified category
     */
    List<MenuItem> findByCategory(MenuCategory category);

    /**
     * Find all menu items by availability status
     * 
     * @param isAvailable Availability status to filter by
     * @return List of available or unavailable menu items
     */
    List<MenuItem> findByIsAvailable(Boolean isAvailable);

    /**
     * Find menu items by category and availability
     * 
     * @param category    The menu category
     * @param isAvailable Availability status
     * @return List of menu items matching both criteria
     */
    List<MenuItem> findByCategoryAndIsAvailable(MenuCategory category, Boolean isAvailable);

    /**
     * Search menu items by name (case-insensitive, partial match)
     * 
     * @param name The name or partial name to search for
     * @return List of menu items matching the search term
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    List<MenuItem> searchByName(String name);

    /**
     * Search available menu items by name
     * 
     * @param name The name or partial name to search for
     * @return List of available menu items matching the search term
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' }, 'isAvailable': true }")
    List<MenuItem> searchAvailableByName(String name);

    /**
     * Find menu items by name (exact match, case-insensitive)
     * 
     * @param name The exact name to search for
     * @return Optional containing the menu item if found
     */
    Optional<MenuItem> findByNameIgnoreCase(String name);

    /**
     * Check if a menu item exists by name (case-insensitive)
     * 
     * @param name The name to check
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Find all menu items ordered by name
     * 
     * @return List of all menu items sorted alphabetically by name
     */
    List<MenuItem> findAllByOrderByNameAsc();

    /**
     * Find all available menu items ordered by category then name
     * 
     * @return List of available menu items sorted by category and name
     */
    List<MenuItem> findByIsAvailableTrueOrderByCategoryAscNameAsc();

    /**
     * Find menu items by multiple categories
     * 
     * @param categories List of categories to filter by
     * @return List of menu items in any of the specified categories
     */
    List<MenuItem> findByCategoryIn(List<MenuCategory> categories);

    /**
     * Count menu items by category
     * 
     * @param category The category to count
     * @return Number of menu items in the category
     */
    long countByCategory(MenuCategory category);

    /**
     * Count available menu items
     * 
     * @return Number of available menu items
     */
    long countByIsAvailableTrue();

    /**
     * Custom query to search by name in a specific category
     * 
     * @param name     Name to search for
     * @param category Category to filter by
     * @return List of menu items matching both criteria
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' }, 'category': ?1 }")
    List<MenuItem> searchByNameAndCategory(String name, MenuCategory category);
}
