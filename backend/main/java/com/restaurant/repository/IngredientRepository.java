package com.restaurant.repository;

import com.restaurant.model.Ingredient;
import com.restaurant.model.Unit;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Ingredient Repository
 * 
 * MongoDB repository for Ingredient entity with custom queries.
 * Provides CRUD operations and specialized inventory queries.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface IngredientRepository extends MongoRepository<Ingredient, String> {

    /**
     * Find ingredient by name (case-insensitive)
     * 
     * @param name Ingredient name
     * @return Optional containing ingredient if found
     */
    Optional<Ingredient> findByNameIgnoreCase(String name);

    /**
     * Check if ingredient exists by name (case-insensitive)
     * 
     * @param name Ingredient name
     * @return true if exists
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Find all ingredients ordered by name
     * 
     * @return List of ingredients sorted alphabetically
     */
    List<Ingredient> findAllByOrderByNameAsc();

    /**
     * Find ingredients by category
     * 
     * @param category Category name
     * @return List of ingredients in category
     */
    List<Ingredient> findByCategory(String category);

    /**
     * Find ingredients by supplier
     * 
     * @param supplier Supplier name
     * @return List of ingredients from supplier
     */
    List<Ingredient> findBySupplier(String supplier);

    /**
     * Find ingredients by unit
     * 
     * @param unit Measurement unit
     * @return List of ingredients with that unit
     */
    List<Ingredient> findByUnit(Unit unit);

    /**
     * Find low-stock items (quantity < minimumLevel)
     * Using MongoDB query to compare fields
     * 
     * @return List of ingredients below minimum level
     */
    @Query("{ $expr: { $lt: ['$quantity', '$minimumLevel'] } }")
    List<Ingredient> findLowStockItems();

    /**
     * Find items expiring before a certain date
     * 
     * @param date Expiry date threshold
     * @return List of ingredients expiring before date
     */
    @Query("{ 'expiryDate': { $lt: ?0, $ne: null } }")
    List<Ingredient> findExpiringBefore(LocalDate date);

    /**
     * Find items expiring between two dates
     * 
     * @param startDate Start date
     * @param endDate   End date
     * @return List of ingredients expiring in range
     */
    @Query("{ 'expiryDate': { $gte: ?0, $lte: ?1 } }")
    List<Ingredient> findExpiringBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Find expired items (expiryDate < today)
     * 
     * @param today Current date
     * @return List of expired ingredients
     */
    @Query("{ 'expiryDate': { $lt: ?0, $ne: null } }")
    List<Ingredient> findExpiredItems(LocalDate today);

    /**
     * Search ingredients by name (case-insensitive, partial match)
     * 
     * @param name Search term
     * @return List of matching ingredients
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    List<Ingredient> searchByName(String name);

    /**
     * Find ingredients with quantity less than specified amount
     * 
     * @param quantity Quantity threshold
     * @return List of ingredients below quantity
     */
    List<Ingredient> findByQuantityLessThan(Double quantity);

    /**
     * Find ingredients with quantity greater than specified amount
     * 
     * @param quantity Quantity threshold
     * @return List of ingredients above quantity
     */
    List<Ingredient> findByQuantityGreaterThan(Double quantity);

    /**
     * Find ingredients in specific storage location
     * 
     * @param location Storage location
     * @return List of ingredients in that location
     */
    List<Ingredient> findByStorageLocation(String location);

    /**
     * Count low-stock items
     * 
     * @return Number of items below minimum level
     */
    @Query(value = "{ $expr: { $lt: ['$quantity', '$minimumLevel'] } }", count = true)
    long countLowStockItems();

    /**
     * Find ingredients by category ordered by quantity
     * 
     * @param category Category name
     * @return List of ingredients sorted by quantity
     */
    List<Ingredient> findByCategoryOrderByQuantityAsc(String category);

    /**
     * Find ingredients with null or empty supplier
     * 
     * @return List of ingredients without supplier
     */
    @Query("{ $or: [ { 'supplier': null }, { 'supplier': '' } ] }")
    List<Ingredient> findWithoutSupplier();

    /**
     * Get total count by category
     * 
     * @param category Category name
     * @return Count of ingredients in category
     */
    long countByCategory(String category);

    /**
     * Find ingredients with expiry date set
     * 
     * @return List of ingredients with expiry dates
     */
    @Query("{ 'expiryDate': { $ne: null } }")
    List<Ingredient> findWithExpiryDate();
}
