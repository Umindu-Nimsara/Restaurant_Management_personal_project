package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Supplier Payment Document
 *
 * Tracks individual payment transactions made to a supplier.
 * Stored as a standalone collection ("supplier_payments") rather than
 * embedded so payments can be queried independently across all suppliers.
 *
 * Fields required by spec:
 * supplierId, amount, date, status (PAID / PENDING)
 *
 * Extended fields add real-world usability:
 * invoiceNumber, notes, paidAt, paymentMethod
 *
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "supplier_payments")
public class SupplierPayment {

    /** MongoDB ObjectId */
    @Id
    private String id;

    /** Reference to the owning supplier */
    @Indexed
    private String supplierId;

    /** Supplier display name (denormalised for quick queries) */
    private String supplierName;

    /** Payment amount */
    private BigDecimal amount;

    /**
     * Payment due / reference date.
     * Stored as LocalDate because time-of-day is irrelevant for accounting.
     */
    private LocalDate date;

    /** Current payment state */
    private PaymentStatus status = PaymentStatus.PENDING;

    /** Invoice or PO reference number (optional) */
    private String invoiceNumber;

    /** Payment method: CASH, BANK_TRANSFER, CHECK, etc. (optional) */
    private String paymentMethod;

    /** Free-text notes (optional) */
    private String notes;

    /** Timestamp when payment was actually settled (null until PAID) */
    private LocalDateTime paidAt;

    /** Record creation timestamp */
    @CreatedDate
    private LocalDateTime createdAt;

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Mark payment as paid and stamp the time */
    public void markAsPaid() {
        this.status = PaymentStatus.PAID;
        this.paidAt = LocalDateTime.now();
    }

    /** Return true if overdue (still pending and date is in the past) */
    public boolean isOverdue() {
        return status == PaymentStatus.PENDING
                && date != null
                && date.isBefore(LocalDate.now());
    }
}
