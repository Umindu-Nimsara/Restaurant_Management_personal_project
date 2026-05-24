package com.restaurant.service;

import com.restaurant.dto.RatingRequest;
import com.restaurant.model.ContractStatus;
import com.restaurant.model.DeliveryStatus;
import com.restaurant.model.Supplier;
import com.restaurant.model.SuppliedItem;
import com.restaurant.model.SupplierDelivery;
import com.restaurant.model.SupplierPayment;
import com.restaurant.model.PaymentStatus;
import com.restaurant.repository.SupplierDeliveryRepository;
import com.restaurant.repository.SupplierPaymentRepository;
import com.restaurant.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Supplier Service
 * 
 * Business logic for supplier management operations.
 * 
 * Features:
 * - CRUD operations for suppliers
 * - Email uniqueness validation
 * - Contract status management
 * - Supplied items management
 * - Search and filtering
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierPaymentRepository supplierPaymentRepository;
    private final SupplierDeliveryRepository supplierDeliveryRepository;

    /**
     * Get all suppliers
     * 
     * @return List of all suppliers
     */
    public List<Supplier> getAllSuppliers() {
        log.info("Fetching all suppliers");
        return supplierRepository.findAll();
    }

    /**
     * Get supplier by ID
     * 
     * @param id Supplier ID
     * @return Supplier
     * @throws RuntimeException if supplier not found
     */
    public Supplier getSupplierById(String id) {
        log.info("Fetching supplier with ID: {}", id);
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with ID: " + id));
    }

    /**
     * Get supplier by email
     * 
     * @param email Email address
     * @return Optional supplier
     */
    public Optional<Supplier> getSupplierByEmail(String email) {
        log.info("Fetching supplier with email: {}", email);
        return supplierRepository.findByEmail(email);
    }

    /**
     * Create a new supplier
     * 
     * @param supplier Supplier to create
     * @return Created supplier
     * @throws RuntimeException if email already exists
     */
    @Transactional
    public Supplier createSupplier(Supplier supplier) {
        log.info("Creating new supplier: {}", supplier.getName());

        // Validate email uniqueness
        if (supplier.getEmail() != null && supplierRepository.existsByEmail(supplier.getEmail())) {
            throw new RuntimeException("Supplier with email " + supplier.getEmail() + " already exists");
        }

        // Set default values
        if (supplier.getContractStatus() == null) {
            supplier.setContractStatus(ContractStatus.ACTIVE);
        }

        if (supplier.getSuppliedItems() == null) {
            supplier.setSuppliedItems(List.of());
        }

        // Save and return
        Supplier savedSupplier = supplierRepository.save(supplier);
        log.info("Supplier created successfully with ID: {}", savedSupplier.getId());

        return savedSupplier;
    }

    /**
     * Update an existing supplier
     * 
     * @param id       Supplier ID
     * @param supplier Updated supplier data
     * @return Updated supplier
     * @throws RuntimeException if supplier not found or email conflict
     */
    @Transactional
    public Supplier updateSupplier(String id, Supplier supplier) {
        log.info("Updating supplier with ID: {}", id);

        // Check if supplier exists
        Supplier existingSupplier = getSupplierById(id);

        // Validate email uniqueness (if email is being changed)
        if (supplier.getEmail() != null && !supplier.getEmail().equals(existingSupplier.getEmail())) {
            if (supplierRepository.existsByEmail(supplier.getEmail())) {
                throw new RuntimeException("Supplier with email " + supplier.getEmail() + " already exists");
            }
        }

        // Update fields
        if (supplier.getName() != null) {
            existingSupplier.setName(supplier.getName());
        }
        if (supplier.getContactPerson() != null) {
            existingSupplier.setContactPerson(supplier.getContactPerson());
        }
        if (supplier.getEmail() != null) {
            existingSupplier.setEmail(supplier.getEmail());
        }
        if (supplier.getPhone() != null) {
            existingSupplier.setPhone(supplier.getPhone());
        }
        if (supplier.getAddress() != null) {
            existingSupplier.setAddress(supplier.getAddress());
        }
        if (supplier.getContractStatus() != null) {
            existingSupplier.setContractStatus(supplier.getContractStatus());
        }
        if (supplier.getSuppliedItems() != null) {
            existingSupplier.setSuppliedItems(supplier.getSuppliedItems());
        }
        if (supplier.getNotes() != null) {
            existingSupplier.setNotes(supplier.getNotes());
        }
        if (supplier.getPaymentTerms() != null) {
            existingSupplier.setPaymentTerms(supplier.getPaymentTerms());
        }
        if (supplier.getQualityRating() != null) {
            existingSupplier.setQualityRating(supplier.getQualityRating());
        }
        if (supplier.getTimelinessRating() != null) {
            existingSupplier.setTimelinessRating(supplier.getTimelinessRating());
        }
        if (supplier.getPriceRating() != null) {
            existingSupplier.setPriceRating(supplier.getPriceRating());
        }
        // Recalculate average if any rating dimension was touched
        existingSupplier.recalculateAverageRating();

        // Save and return
        Supplier updatedSupplier = supplierRepository.save(existingSupplier);
        log.info("Supplier updated successfully: {}", id);

        return updatedSupplier;
    }

    /**
     * Delete a supplier
     * 
     * @param id Supplier ID
     * @throws RuntimeException if supplier not found
     */
    @Transactional
    public void deleteSupplier(String id) {
        log.info("Deleting supplier with ID: {}", id);

        // Check if supplier exists
        if (!supplierRepository.existsById(id)) {
            throw new RuntimeException("Supplier not found with ID: " + id);
        }

        supplierRepository.deleteById(id);
        log.info("Supplier deleted successfully: {}", id);
    }

    /**
     * Get supplied items for a supplier
     * 
     * @param id Supplier ID
     * @return List of supplied items
     */
    public List<SuppliedItem> getSuppliedItems(String id) {
        log.info("Fetching supplied items for supplier: {}", id);
        Supplier supplier = getSupplierById(id);
        return supplier.getSuppliedItems();
    }

    /**
     * Add a supplied item to supplier
     * 
     * @param id   Supplier ID
     * @param item Supplied item to add
     * @return Updated supplier
     */
    @Transactional
    public Supplier addSuppliedItem(String id, SuppliedItem item) {
        log.info("Adding supplied item to supplier: {}", id);

        Supplier supplier = getSupplierById(id);
        supplier.addSuppliedItem(item);

        Supplier updatedSupplier = supplierRepository.save(supplier);
        log.info("Supplied item added successfully");

        return updatedSupplier;
    }

    /**
     * Remove a supplied item from supplier
     * 
     * @param id       Supplier ID
     * @param itemName Item name to remove
     * @return Updated supplier
     */
    @Transactional
    public Supplier removeSuppliedItem(String id, String itemName) {
        log.info("Removing supplied item '{}' from supplier: {}", itemName, id);

        Supplier supplier = getSupplierById(id);
        boolean removed = supplier.removeSuppliedItem(itemName);

        if (!removed) {
            throw new RuntimeException("Supplied item not found: " + itemName);
        }

        Supplier updatedSupplier = supplierRepository.save(supplier);
        log.info("Supplied item removed successfully");

        return updatedSupplier;
    }

    /**
     * Get suppliers by contract status
     * 
     * @param status Contract status
     * @return List of suppliers
     */
    public List<Supplier> getSuppliersByStatus(ContractStatus status) {
        log.info("Fetching suppliers with status: {}", status);
        return supplierRepository.findByContractStatus(status);
    }

    /**
     * Get active suppliers only
     * 
     * @return List of active suppliers
     */
    public List<Supplier> getActiveSuppliers() {
        log.info("Fetching active suppliers");
        return supplierRepository.findActiveSuppliers();
    }

    /**
     * Search suppliers by name
     * 
     * @param name Name to search
     * @return List of matching suppliers
     */
    public List<Supplier> searchSuppliersByName(String name) {
        log.info("Searching suppliers by name: {}", name);
        return supplierRepository.findByNameContaining(name);
    }

    /**
     * Find suppliers that supply a specific item
     * 
     * @param itemName Item name
     * @return List of suppliers
     */
    public List<Supplier> findSuppliersByItem(String itemName) {
        log.info("Finding suppliers for item: {}", itemName);
        return supplierRepository.findBySuppliedItemName(itemName);
    }

    /**
     * Find suppliers by category
     * 
     * @param category Category name
     * @return List of suppliers
     */
    public List<Supplier> findSuppliersByCategory(String category) {
        log.info("Finding suppliers for category: {}", category);
        return supplierRepository.findBySuppliedItemCategory(category);
    }

    /**
     * Update supplier contract status
     * 
     * @param id     Supplier ID
     * @param status New contract status
     * @return Updated supplier
     */
    @Transactional
    public Supplier updateContractStatus(String id, ContractStatus status) {
        log.info("Updating contract status for supplier {}: {}", id, status);

        Supplier supplier = getSupplierById(id);
        supplier.setContractStatus(status);

        Supplier updatedSupplier = supplierRepository.save(supplier);
        log.info("Contract status updated successfully");

        return updatedSupplier;
    }

    // =========================================================================
    // PAYMENT TRACKING
    // =========================================================================

    /**
     * Record a new payment for a supplier.
     * The supplierId must refer to an existing supplier.
     *
     * POST /api/suppliers/{id}/payments
     *
     * @param supplierId Supplier ID
     * @param payment    Payment payload (amount, date, status, etc.)
     * @return Persisted payment record
     */
    @Transactional
    public SupplierPayment createPayment(String supplierId, SupplierPayment payment) {
        log.info("Recording payment for supplier: {}", supplierId);

        Supplier supplier = getSupplierById(supplierId); // validates existence

        payment.setSupplierId(supplierId);
        payment.setSupplierName(supplier.getName());

        if (payment.getStatus() == null) {
            payment.setStatus(PaymentStatus.PENDING);
        }

        SupplierPayment saved = supplierPaymentRepository.save(payment);
        log.info("Payment recorded with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Retrieve all payment records for a supplier, optionally filtered by status.
     *
     * GET /api/suppliers/{id}/payments[?status=PAID|PENDING|OVERDUE]
     *
     * @param supplierId Supplier ID
     * @param status     Optional status filter
     * @return List of payments
     */
    public List<SupplierPayment> getPaymentsForSupplier(String supplierId,
            PaymentStatus status) {
        log.info("Fetching payments for supplier: {} [status={}]", supplierId, status);
        getSupplierById(supplierId); // validate supplier exists

        if (status != null) {
            return supplierPaymentRepository.findBySupplierIdAndStatus(supplierId, status);
        }
        return supplierPaymentRepository.findBySupplierId(supplierId);
    }

    /**
     * Mark a payment as PAID.
     *
     * PATCH /api/suppliers/{supplierId}/payments/{paymentId}/pay
     *
     * @param supplierId Supplier ID (validated)
     * @param paymentId  Payment ID
     * @return Updated payment
     */
    @Transactional
    public SupplierPayment markPaymentAsPaid(String supplierId, String paymentId) {
        log.info("Marking payment {} as paid for supplier {}", paymentId, supplierId);

        SupplierPayment payment = supplierPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + paymentId));

        if (!payment.getSupplierId().equals(supplierId)) {
            throw new RuntimeException("Payment does not belong to supplier: " + supplierId);
        }

        payment.markAsPaid();
        return supplierPaymentRepository.save(payment);
    }

    /**
     * Retrieve all overdue payments across all suppliers.
     *
     * GET /api/suppliers/payments/overdue
     *
     * @return List of overdue payment records
     */
    public List<SupplierPayment> getOverduePayments() {
        log.info("Fetching all overdue payments");
        return supplierPaymentRepository.findOverduePayments(LocalDate.now());
    }

    // =========================================================================
    // DELIVERY SCHEDULE
    // =========================================================================

    /**
     * Schedule a new delivery from a supplier.
     *
     * POST /api/suppliers/deliveries
     *
     * @param delivery Delivery payload
     * @return Persisted delivery record
     */
    @Transactional
    public SupplierDelivery createDelivery(SupplierDelivery delivery) {
        log.info("Scheduling delivery for supplier: {}", delivery.getSupplierId());

        Supplier supplier = getSupplierById(delivery.getSupplierId());
        delivery.setSupplierName(supplier.getName());

        if (delivery.getStatus() == null) {
            delivery.setStatus(DeliveryStatus.SCHEDULED);
        }

        if (delivery.getItems() == null) {
            delivery.setItems(List.of());
        }

        SupplierDelivery saved = supplierDeliveryRepository.save(delivery);
        log.info("Delivery scheduled with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Retrieve all upcoming (active, future) deliveries across all suppliers.
     *
     * GET /api/suppliers/deliveries/upcoming
     *
     * @return List of upcoming deliveries sorted by expectedDate ASC
     */
    public List<SupplierDelivery> getUpcomingDeliveries() {
        log.info("Fetching upcoming deliveries");
        return supplierDeliveryRepository.findUpcomingDeliveries(LocalDate.now());
    }

    /**
     * Retrieve all deliveries for a specific supplier.
     *
     * GET /api/suppliers/{id}/deliveries
     *
     * @param supplierId Supplier ID
     * @return List of supplier deliveries
     */
    public List<SupplierDelivery> getDeliveriesForSupplier(String supplierId) {
        log.info("Fetching deliveries for supplier: {}", supplierId);
        getSupplierById(supplierId);
        return supplierDeliveryRepository.findBySupplierId(supplierId);
    }

    /**
     * Update a delivery's status (e.g. SCHEDULED → IN_TRANSIT → DELIVERED).
     *
     * PATCH /api/suppliers/deliveries/{id}/status
     *
     * @param deliveryId Delivery ID
     * @param status     New status
     * @return Updated delivery
     */
    @Transactional
    public SupplierDelivery updateDeliveryStatus(String deliveryId, DeliveryStatus status) {
        log.info("Updating delivery {} status to {}", deliveryId, status);

        SupplierDelivery delivery = supplierDeliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found: " + deliveryId));

        delivery.setStatus(status);
        if (status == DeliveryStatus.DELIVERED) {
            delivery.markAsDelivered();
        }

        return supplierDeliveryRepository.save(delivery);
    }

    /**
     * Retrieve all overdue deliveries across all suppliers.
     *
     * GET /api/suppliers/deliveries/overdue
     *
     * @return List of overdue deliveries
     */
    public List<SupplierDelivery> getOverdueDeliveries() {
        log.info("Fetching all overdue deliveries");
        return supplierDeliveryRepository.findOverdueDeliveries(LocalDate.now());
    }

    // =========================================================================
    // SUPPLIER RATING
    // =========================================================================

    /**
     * Update the multi-dimensional rating for a supplier.
     * Automatically computes and persists averageRating.
     *
     * PATCH /api/suppliers/{id}/rating
     *
     * @param id      Supplier ID
     * @param request Rating dimensions + optional comment
     * @return Updated supplier
     */
    @Transactional
    public Supplier updateRating(String id, RatingRequest request) {
        log.info("Updating rating for supplier: {}", id);

        Supplier supplier = getSupplierById(id);

        supplier.setQualityRating(request.getQualityRating());
        supplier.setTimelinessRating(request.getTimelinessRating());
        supplier.setPriceRating(request.getPriceRating());
        supplier.recalculateAverageRating();

        if (request.getComment() != null) {
            supplier.setRatingComment(request.getComment());
        }

        Supplier updated = supplierRepository.save(supplier);
        log.info("Rating updated — averageRating: {}", updated.getAverageRating());
        return updated;
    }

    // =========================================================================
    // STATISTICS (extended)
    // =========================================================================

    /**
     * Get supplier statistics (existing method — kept unchanged).
     */
    public SupplierStatistics getStatistics() {
        log.info("Calculating supplier statistics");

        long totalSuppliers = supplierRepository.count();
        long activeSuppliers = supplierRepository.countByContractStatus(ContractStatus.ACTIVE);
        long inactiveSuppliers = supplierRepository.countByContractStatus(ContractStatus.INACTIVE);
        long suspendedSuppliers = supplierRepository.countByContractStatus(ContractStatus.SUSPENDED);

        return new SupplierStatistics(
                totalSuppliers,
                activeSuppliers,
                inactiveSuppliers,
                suspendedSuppliers);
    }

    /**
     * Supplier statistics inner record
     */
    public record SupplierStatistics(
            long totalSuppliers,
            long activeSuppliers,
            long inactiveSuppliers,
            long suspendedSuppliers) {
    }
}
