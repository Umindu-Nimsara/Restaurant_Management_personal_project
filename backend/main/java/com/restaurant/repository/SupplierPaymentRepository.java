package com.restaurant.repository;

import com.restaurant.model.PaymentStatus;
import com.restaurant.model.SupplierPayment;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Supplier Payment Repository
 *
 * Spring Data MongoDB repository for SupplierPayment.
 * Provides CRUD plus domain-specific finders.
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface SupplierPaymentRepository extends MongoRepository<SupplierPayment, String> {

    /**
     * All payments for a specific supplier, newest first.
     */
    List<SupplierPayment> findBySupplierId(String supplierId);

    /**
     * Payments for a supplier filtered by status.
     */
    List<SupplierPayment> findBySupplierIdAndStatus(String supplierId, PaymentStatus status);

    /**
     * All payments with a given status across all suppliers.
     */
    List<SupplierPayment> findByStatus(PaymentStatus status);

    /**
     * Payments due on or before a specific date that are still pending.
     * Used to detect overdue payments.
     */
    @Query("{ 'date': { $lte: ?0 }, 'status': 'PENDING' }")
    List<SupplierPayment> findOverduePayments(LocalDate cutoffDate);

    /**
     * Payments within a date range for a supplier.
     */
    @Query("{ 'supplierId': ?0, 'date': { $gte: ?1, $lte: ?2 } }")
    List<SupplierPayment> findBySupplierIdAndDateBetween(String supplierId,
            LocalDate startDate,
            LocalDate endDate);

    /**
     * Total paid amount for a supplier (use with aggregation if needed;
     * here we return records and sum in service layer for simplicity).
     */
    @Query("{ 'supplierId': ?0, 'status': 'PAID' }")
    List<SupplierPayment> findPaidPaymentsBySupplierId(String supplierId);

    /**
     * Count pending payments per supplier.
     */
    long countBySupplierIdAndStatus(String supplierId, PaymentStatus status);
}
