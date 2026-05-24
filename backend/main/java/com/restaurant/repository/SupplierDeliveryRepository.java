package com.restaurant.repository;

import com.restaurant.model.DeliveryStatus;
import com.restaurant.model.SupplierDelivery;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Supplier Delivery Repository
 *
 * Spring Data MongoDB repository for SupplierDelivery.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface SupplierDeliveryRepository extends MongoRepository<SupplierDelivery, String> {

    /**
     * All deliveries for a specific supplier.
     */
    List<SupplierDelivery> findBySupplierId(String supplierId);

    /**
     * Deliveries for a supplier with a given status.
     */
    List<SupplierDelivery> findBySupplierIdAndStatus(String supplierId, DeliveryStatus status);

    /**
     * All deliveries with a given status.
     */
    List<SupplierDelivery> findByStatus(DeliveryStatus status);

    /**
     * Upcoming deliveries: SCHEDULED or IN_TRANSIT, expected on/after today.
     * Ordered by expectedDate ascending so the nearest delivery comes first.
     */
    @Query("{ 'status': { $in: ['SCHEDULED', 'IN_TRANSIT', 'DELAYED'] }, 'expectedDate': { $gte: ?0 } }")
    List<SupplierDelivery> findUpcomingDeliveries(LocalDate fromDate);

    /**
     * Deliveries expected between two dates (for calendar view).
     */
    @Query("{ 'expectedDate': { $gte: ?0, $lte: ?1 } }")
    List<SupplierDelivery> findByExpectedDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Deliveries that are overdue:
     * still active (not DELIVERED/CANCELLED) but expectedDate < today.
     */
    @Query("{ 'status': { $in: ['SCHEDULED', 'IN_TRANSIT', 'DELAYED'] }, 'expectedDate': { $lt: ?0 } }")
    List<SupplierDelivery> findOverdueDeliveries(LocalDate today);

    /**
     * All deliveries for a supplier within a date range.
     */
    @Query("{ 'supplierId': ?0, 'expectedDate': { $gte: ?1, $lte: ?2 } }")
    List<SupplierDelivery> findBySupplierIdAndExpectedDateBetween(String supplierId,
            LocalDate startDate,
            LocalDate endDate);
}
