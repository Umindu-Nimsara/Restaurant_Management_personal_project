package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Supplier Delivery Document
 *
 * Represents a scheduled or completed delivery from a supplier.
 * Stored as a standalone collection so deliveries can be queried
 * cross-supplier (e.g. "all upcoming deliveries next week").
 *
 * Fields required by spec:
 * supplierId, expectedDate, items[], status
 *
 * Extended fields:
 * actualDeliveryDate, driverName, trackingNumber, notes
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "supplier_deliveries")
public class SupplierDelivery {

    /** MongoDB ObjectId */
    @Id
    private String id;

    /** Reference to the owning supplier */
    @Indexed
    private String supplierId;

    /** Supplier display name (denormalised for quick listing) */
    private String supplierName;

    /** Date delivery is expected to arrive */
    @Indexed
    private LocalDate expectedDate;

    /** Actual date delivery arrived (null until DELIVERED) */
    private LocalDate actualDeliveryDate;

    /** Line-items included in this delivery */
    private List<DeliveryItem> items = new ArrayList<>();

    /** Current delivery lifecycle state */
    private DeliveryStatus status = DeliveryStatus.SCHEDULED;

    /** Driver / courier name (optional) */
    private String driverName;

    /** Tracking or reference number (optional) */
    private String trackingNumber;

    /** Additional notes (optional) */
    private String notes;

    /** Record creation timestamp */
    @CreatedDate
    private LocalDateTime createdAt;

    /** Last update timestamp */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** True when the delivery is still open / awaiting arrival */
    public boolean isUpcoming() {
        return status != null && status.isActive();
    }

    /** Mark delivery as received and stamp actual date */
    public void markAsDelivered() {
        this.status = DeliveryStatus.DELIVERED;
        this.actualDeliveryDate = LocalDate.now();
    }

    /** True if delivery is overdue (still active but expected date passed) */
    public boolean isOverdue() {
        return isUpcoming()
                && expectedDate != null
                && expectedDate.isBefore(LocalDate.now());
    }
}
