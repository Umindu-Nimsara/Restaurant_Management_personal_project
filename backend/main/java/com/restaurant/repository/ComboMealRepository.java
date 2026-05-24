package com.restaurant.repository;

import com.restaurant.model.ComboMeal;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * ComboMeal Repository
 * 
 * MongoDB repository for ComboMeal entity with custom query methods.
 * Provides CRUD operations and custom search/filter queries.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface ComboMealRepository extends MongoRepository<ComboMeal, String> {

    /**
     * Find all available combo meals
     * 
     * @param isAvailable Availability status
     * @return List of available or unavailable combos
     */
    List<ComboMeal> findByIsAvailable(Boolean isAvailable);

    /**
     * Search combo meals by name (case-insensitive, partial match)
     * 
     * @param name The name or partial name to search for
     * @return List of combo meals matching the search term
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    List<ComboMeal> searchByName(String name);

    /**
     * Find combo meal by exact name (case-insensitive)
     * 
     * @param name The exact name to search for
     * @return Optional containing the combo meal if found
     */
    Optional<ComboMeal> findByNameIgnoreCase(String name);

    /**
     * Check if a combo meal exists by name (case-insensitive)
     * 
     * @param name The name to check
     * @return true if exists, false otherwise
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Find all combo meals ordered by name
     * 
     * @return List of all combo meals sorted alphabetically
     */
    List<ComboMeal> findAllByOrderByNameAsc();

    /**
     * Find combos by category
     * 
     * @param category Combo category
     * @return List of combos in the category
     */
    List<ComboMeal> findByComboCategory(String category);

    /**
     * Find currently valid combos based on date
     * 
     * @param now Current date/time
     * @return List of valid combos
     */
    @Query("{ $and: [ " +
            "{ $or: [ { 'validFrom': null }, { 'validFrom': { $lte: ?0 } } ] }, " +
            "{ $or: [ { 'validUntil': null }, { 'validUntil': { $gte: ?0 } } ] } " +
            "] }")
    List<ComboMeal> findValidCombos(LocalDateTime now);

    /**
     * Find available and currently valid combos
     * 
     * @param isAvailable Availability status
     * @param now         Current date/time
     * @return List of available valid combos
     */
    @Query("{ 'isAvailable': ?0, " +
            "$and: [ " +
            "{ $or: [ { 'validFrom': null }, { 'validFrom': { $lte: ?1 } } ] }, " +
            "{ $or: [ { 'validUntil': null }, { 'validUntil': { $gte: ?1 } } ] } " +
            "] }")
    List<ComboMeal> findAvailableValidCombos(Boolean isAvailable, LocalDateTime now);

    /**
     * Find combos containing a specific menu item
     * 
     * @param menuItemId ID of the menu item
     * @return List of combos containing the item
     */
    @Query("{ 'menuItems.$id': ?0 }")
    List<ComboMeal> findByMenuItemId(String menuItemId);

    /**
     * Count available combos
     * 
     * @return Number of available combo meals
     */
    long countByIsAvailableTrue();

    /**
     * Find combos expiring soon
     * 
     * @param startDate Start of range
     * @param endDate   End of range
     * @return List of combos expiring in the date range
     */
    @Query("{ 'validUntil': { $gte: ?0, $lte: ?1 } }")
    List<ComboMeal> findExpiringSoon(LocalDateTime startDate, LocalDateTime endDate);
}
