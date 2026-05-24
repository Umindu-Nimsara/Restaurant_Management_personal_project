package com.restaurant.repository;

import com.restaurant.model.ContractStatus;
import com.restaurant.model.Supplier;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Supplier Repository
 * 
 * Spring Data MongoDB repository for Supplier entity operations.
 * 
 * Provides:
 * - Basic CRUD operations (inherited from MongoRepository)
 * - Custom query methods
 * - Email lookup
 * - Contract status filtering
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface SupplierRepository extends MongoRepository<Supplier, String> {

    /**
     * Find supplier by email address
     * 
     * @param email Email address
     * @return Optional supplier
     */
    Optional<Supplier> findByEmail(String email);

    /**
     * Check if supplier exists by email
     * 
     * @param email Email address
     * @return True if exists
     */
    boolean existsByEmail(String email);

    /**
     * Find suppliers by contract status
     * 
     * @param status Contract status
     * @return List of suppliers
     */
    List<Supplier> findByContractStatus(ContractStatus status);

    /**
     * Find active suppliers only
     * 
     * @return List of active suppliers
     */
    @Query("{ 'contractStatus': 'ACTIVE' }")
    List<Supplier> findActiveSuppliers();

    /**
     * Find suppliers by name (case-insensitive partial match)
     * 
     * @param name Supplier name
     * @return List of matching suppliers
     */
    @Query("{ 'name': { $regex: ?0, $options: 'i' } }")
    List<Supplier> findByNameContaining(String name);

    /**
     * Find suppliers that supply a specific item
     * 
     * @param itemName Item name
     * @return List of suppliers
     */
    @Query("{ 'suppliedItems.itemName': { $regex: ?0, $options: 'i' } }")
    List<Supplier> findBySuppliedItemName(String itemName);

    /**
     * Find suppliers by category
     * 
     * @param category Category name
     * @return List of suppliers
     */
    @Query("{ 'suppliedItems.category': { $regex: ?0, $options: 'i' } }")
    List<Supplier> findBySuppliedItemCategory(String category);

    /**
     * Count suppliers by contract status
     * 
     * @param status Contract status
     * @return Count
     */
    long countByContractStatus(ContractStatus status);

    /**
     * Find suppliers with rating above threshold
     * 
     * @param minRating Minimum rating
     * @return List of suppliers
     */
    @Query("{ 'rating': { $gte: ?0 } }")
    List<Supplier> findByRatingGreaterThanEqual(Integer minRating);
}
