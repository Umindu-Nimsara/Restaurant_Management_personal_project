package com.restaurant.controller;

import com.restaurant.dto.RatingRequest;
import com.restaurant.model.ContractStatus;
import com.restaurant.model.DeliveryStatus;
import com.restaurant.model.PaymentStatus;
import com.restaurant.model.Supplier;
import com.restaurant.model.SuppliedItem;
import com.restaurant.model.SupplierDelivery;
import com.restaurant.model.SupplierPayment;
import com.restaurant.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Supplier Controller
 * 
 * REST API endpoints for supplier management.
 * 
 * Endpoints:
 * - GET /api/suppliers - Get all suppliers
 * - GET /api/suppliers/{id} - Get supplier by ID
 * - POST /api/suppliers - Create new supplier
 * - PUT /api/suppliers/{id} - Update supplier
 * - DELETE /api/suppliers/{id} - Delete supplier
 * - GET /api/suppliers/{id}/items - Get supplied items
 * - POST /api/suppliers/{id}/items - Add supplied item
 * - DELETE /api/suppliers/{id}/items/{itemName} - Remove supplied item
 * - GET /api/suppliers/statistics - Get supplier statistics
 * - PATCH /api/suppliers/{id}/status - Update contract status
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/suppliers")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class SupplierController {

    private final SupplierService supplierService;

    /**
     * Get all suppliers
     * 
     * @param status Optional filter by contract status
     * @param name   Optional search by name
     * @param item   Optional filter by supplied item
     * @return List of suppliers
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getAllSuppliers(
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String item) {

        try {
            List<Supplier> suppliers;

            if (status != null) {
                suppliers = supplierService.getSuppliersByStatus(status);
            } else if (name != null && !name.isEmpty()) {
                suppliers = supplierService.searchSuppliersByName(name);
            } else if (item != null && !item.isEmpty()) {
                suppliers = supplierService.findSuppliersByItem(item);
            } else {
                suppliers = supplierService.getAllSuppliers();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Suppliers retrieved successfully");
            response.put("data", suppliers);
            response.put("count", suppliers.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching suppliers", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get supplier by ID
     * 
     * @param id Supplier ID
     * @return Supplier details
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getSupplierById(@PathVariable String id) {
        try {
            Supplier supplier = supplierService.getSupplierById(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier retrieved successfully");
            response.put("data", supplier);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Supplier not found: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            log.error("Error fetching supplier: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Create a new supplier
     * 
     * @param supplier Supplier data
     * @return Created supplier
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createSupplier(@RequestBody Supplier supplier) {
        try {
            Supplier createdSupplier = supplierService.createSupplier(supplier);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier created successfully");
            response.put("data", createdSupplier);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            log.error("Error creating supplier", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Error creating supplier", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Update an existing supplier
     * 
     * @param id       Supplier ID
     * @param supplier Updated supplier data
     * @return Updated supplier
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateSupplier(
            @PathVariable String id,
            @RequestBody Supplier supplier) {

        try {
            Supplier updatedSupplier = supplierService.updateSupplier(id, supplier);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier updated successfully");
            response.put("data", updatedSupplier);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error updating supplier: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Error updating supplier: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Delete a supplier
     * 
     * @param id Supplier ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteSupplier(@PathVariable String id) {
        try {
            supplierService.deleteSupplier(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier deleted successfully");

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error deleting supplier: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            log.error("Error deleting supplier: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get supplied items for a supplier
     * 
     * @param id Supplier ID
     * @return List of supplied items
     */
    @GetMapping("/{id}/items")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF')")
    public ResponseEntity<Map<String, Object>> getSuppliedItems(@PathVariable String id) {
        try {
            List<SuppliedItem> items = supplierService.getSuppliedItems(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplied items retrieved successfully");
            response.put("data", items);
            response.put("count", items.size());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error fetching supplied items: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            log.error("Error fetching supplied items: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Add a supplied item to supplier
     * 
     * @param id   Supplier ID
     * @param item Supplied item to add
     * @return Updated supplier
     */
    @PostMapping("/{id}/items")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> addSuppliedItem(
            @PathVariable String id,
            @RequestBody SuppliedItem item) {

        try {
            Supplier updatedSupplier = supplierService.addSuppliedItem(id, item);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplied item added successfully");
            response.put("data", updatedSupplier);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error adding supplied item: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Error adding supplied item: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Remove a supplied item from supplier
     * 
     * @param id       Supplier ID
     * @param itemName Item name to remove
     * @return Updated supplier
     */
    @DeleteMapping("/{id}/items/{itemName}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> removeSuppliedItem(
            @PathVariable String id,
            @PathVariable String itemName) {

        try {
            Supplier updatedSupplier = supplierService.removeSuppliedItem(id, itemName);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplied item removed successfully");
            response.put("data", updatedSupplier);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error removing supplied item: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Error removing supplied item: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get supplier statistics
     * 
     * @return Supplier statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        try {
            SupplierService.SupplierStatistics stats = supplierService.getStatistics();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Statistics retrieved successfully");
            response.put("data", stats);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching statistics", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Update supplier contract status
     * 
     * @param id     Supplier ID
     * @param status New contract status
     * @return Updated supplier
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateContractStatus(
            @PathVariable String id,
            @RequestParam ContractStatus status) {

        try {
            Supplier updatedSupplier = supplierService.updateContractStatus(id, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Contract status updated successfully");
            response.put("data", updatedSupplier);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error updating contract status: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Error updating contract status: {}", id, e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Get active suppliers only
     * 
     * @return List of active suppliers
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF')")
    public ResponseEntity<Map<String, Object>> getActiveSuppliers() {
        try {
            List<Supplier> suppliers = supplierService.getActiveSuppliers();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Active suppliers retrieved successfully");
            response.put("data", suppliers);
            response.put("count", suppliers.size());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching active suppliers", e);
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    // =========================================================================
    // PAYMENT TRACKING
    // =========================================================================

    /**
     * Record a payment for a supplier.
     * POST /api/suppliers/{id}/payments
     */
    @PostMapping("/{id}/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createPayment(
            @PathVariable String id,
            @RequestBody SupplierPayment payment) {

        try {
            SupplierPayment saved = supplierService.createPayment(id, payment);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment recorded successfully");
            response.put("data", saved);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            log.error("Error creating payment for supplier {}: {}", id, e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Unexpected error creating payment", e);
            return serverError(e);
        }
    }

    /**
     * List all payments for a supplier, with optional status filter.
     * GET /api/suppliers/{id}/payments[?status=PAID|PENDING|OVERDUE]
     */
    @GetMapping("/{id}/payments")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getPayments(
            @PathVariable String id,
            @RequestParam(required = false) PaymentStatus status) {

        try {
            List<SupplierPayment> payments = supplierService.getPaymentsForSupplier(id, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payments retrieved successfully");
            response.put("data", payments);
            response.put("count", payments.size());
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error fetching payments for supplier {}: {}", id, e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            return serverError(e);
        }
    }

    /**
     * Mark a specific payment as PAID.
     * PATCH /api/suppliers/{id}/payments/{paymentId}/pay
     */
    @PatchMapping("/{id}/payments/{paymentId}/pay")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> markPaymentPaid(
            @PathVariable String id,
            @PathVariable String paymentId) {

        try {
            SupplierPayment updated = supplierService.markPaymentAsPaid(id, paymentId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment marked as paid");
            response.put("data", updated);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error marking payment paid: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            return serverError(e);
        }
    }

    /**
     * List all overdue payments across all suppliers.
     * GET /api/suppliers/payments/overdue
     */
    @GetMapping("/payments/overdue")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getOverduePayments() {
        try {
            List<SupplierPayment> payments = supplierService.getOverduePayments();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Overdue payments retrieved");
            response.put("data", payments);
            response.put("count", payments.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching overdue payments", e);
            return serverError(e);
        }
    }

    // =========================================================================
    // DELIVERY SCHEDULE
    // =========================================================================

    /**
     * Schedule a new delivery.
     * POST /api/suppliers/deliveries
     */
    @PostMapping("/deliveries")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> createDelivery(
            @RequestBody SupplierDelivery delivery) {

        try {
            SupplierDelivery saved = supplierService.createDelivery(delivery);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Delivery scheduled successfully");
            response.put("data", saved);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RuntimeException e) {
            log.error("Error scheduling delivery: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            return serverError(e);
        }
    }

    /**
     * List all upcoming deliveries (SCHEDULED / IN_TRANSIT / DELAYED, expected >=
     * today).
     * GET /api/suppliers/deliveries/upcoming
     */
    @GetMapping("/deliveries/upcoming")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getUpcomingDeliveries() {
        try {
            List<SupplierDelivery> deliveries = supplierService.getUpcomingDeliveries();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Upcoming deliveries retrieved");
            response.put("data", deliveries);
            response.put("count", deliveries.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching upcoming deliveries", e);
            return serverError(e);
        }
    }

    /**
     * List all deliveries for a specific supplier.
     * GET /api/suppliers/{id}/deliveries
     */
    @GetMapping("/{id}/deliveries")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF', 'WAITER')")
    public ResponseEntity<Map<String, Object>> getSupplierDeliveries(
            @PathVariable String id) {

        try {
            List<SupplierDelivery> deliveries = supplierService.getDeliveriesForSupplier(id);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Deliveries retrieved");
            response.put("data", deliveries);
            response.put("count", deliveries.size());
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error fetching deliveries for supplier {}: {}", id, e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            return serverError(e);
        }
    }

    /**
     * Update a delivery's status.
     * PATCH /api/suppliers/deliveries/{deliveryId}/status?status=IN_TRANSIT
     */
    @PatchMapping("/deliveries/{deliveryId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF')")
    public ResponseEntity<Map<String, Object>> updateDeliveryStatus(
            @PathVariable String deliveryId,
            @RequestParam DeliveryStatus status) {

        try {
            SupplierDelivery updated = supplierService.updateDeliveryStatus(deliveryId, status);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Delivery status updated to " + status.getDisplayName());
            response.put("data", updated);
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error updating delivery status: {}", e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            return serverError(e);
        }
    }

    /**
     * List all overdue deliveries.
     * GET /api/suppliers/deliveries/overdue
     */
    @GetMapping("/deliveries/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHEF')")
    public ResponseEntity<Map<String, Object>> getOverdueDeliveries() {
        try {
            List<SupplierDelivery> deliveries = supplierService.getOverdueDeliveries();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Overdue deliveries retrieved");
            response.put("data", deliveries);
            response.put("count", deliveries.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error fetching overdue deliveries", e);
            return serverError(e);
        }
    }

    // =========================================================================
    // SUPPLIER RATING
    // =========================================================================

    /**
     * Update multi-dimensional supplier rating.
     * Computes averageRating automatically from the three dimensions.
     *
     * PATCH /api/suppliers/{id}/rating
     * Body: { qualityRating, timelinessRating, priceRating, comment? }
     */
    @PatchMapping("/{id}/rating")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateRating(
            @PathVariable String id,
            @Valid @RequestBody RatingRequest request) {

        try {
            Supplier updated = supplierService.updateRating(id, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Supplier rating updated successfully");
            response.put("data", updated);
            response.put("averageRating", updated.getAverageRating());
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            log.error("Error updating rating for supplier {}: {}", id, e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            return serverError(e);
        }
    }

    // ── Private helper ────────────────────────────────────────────────────────

    /** Build a generic 500 response to avoid duplicating the error map pattern. */
    private ResponseEntity<Map<String, Object>> serverError(Exception e) {
        log.error("Internal server error", e);
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("error", e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
