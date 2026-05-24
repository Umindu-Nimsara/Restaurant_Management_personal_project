package com.restaurant.repository;

import com.restaurant.model.SplitOrder;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Split Order Repository
 * 
 * MongoDB repository for SplitOrder entity.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface SplitOrderRepository extends MongoRepository<SplitOrder, String> {

    /**
     * Find split record by original order ID
     * 
     * @param originalOrderId original order ID
     * @return split order record if found
     */
    Optional<SplitOrder> findByOriginalOrderId(String originalOrderId);

    /**
     * Find split records by requested by user
     * 
     * @param requestedBy username
     * @return list of split records
     */
    List<SplitOrder> findByRequestedBy(String requestedBy);

    /**
     * Check if order has been split
     * 
     * @param originalOrderId original order ID
     * @return true if order has been split
     */
    boolean existsByOriginalOrderId(String originalOrderId);
}
