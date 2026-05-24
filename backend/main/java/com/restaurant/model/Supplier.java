package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Supplier Entity
 * 
 * Represents a supplier who provides items to the restaurant.
 * 
 * Features:
 * - Contact information management
 * - Supplied items tracking
 * - Contract status management
 * - Unique email constraint
 * - Automatic timestamp tracking
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "suppliers")
public class Supplier {

    /**
     * Unique identifier (MongoDB ObjectId)
     */
    @Id
    private String id;

    /**
     * Supplier company name
     * Example: "Fresh Farms Co.", "Ocean Seafood Suppliers"
     */
    private String name;

    /**
     * Contact person's name
     * Example: "John Smith", "Sarah Johnson"
     */
    private String contactPerson;

    /**
     * Email address (unique)
     */
    @Indexed(unique = true)
    private String email;

    /**
     * Phone number
     * Example: "+1-555-0123"
     */
    private String phone;

    /**
     * Physical address
     * Example: "123 Main St, New York, NY 10001"
     */
    private String address;

    /**
     * List of items supplied by this supplier
     */
    private List<SuppliedItem> suppliedItems = new ArrayList<>();

    /**
     * Current contract status
     */
    private ContractStatus contractStatus = ContractStatus.ACTIVE;

    /**
     * Additional notes about the supplier (optional)
     */
    private String notes;

    /**
     * Payment terms (optional)
     * Example: "Net 30", "COD", "50% advance"
     */
    private String paymentTerms;

    // ── Multi-dimensional Supplier Ratings (1.0 – 5.0) ────────────────────

    /**
     * Quality of goods supplied (1.0 – 5.0).
     * Set via PATCH /api/suppliers/{id}/rating
     */
    private BigDecimal qualityRating;

    /**
     * Timeliness of deliveries (1.0 – 5.0).
     */
    private BigDecimal timelinessRating;

    /**
     * Price competitiveness (1.0 – 5.0).
     */
    private BigDecimal priceRating;

    /**
     * Computed average of qualityRating, timelinessRating, priceRating.
     * Automatically updated by recalculateAverageRating().
     */
    private BigDecimal averageRating;

    /** Last rating comment / review note */
    private String ratingComment;

    /**
     * Timestamp when supplier was created
     */
    @CreatedDate
    private LocalDateTime createdAt;

    /**
     * Timestamp when supplier was last updated
     */
    @LastModifiedDate
    private LocalDateTime updatedAt;

    /**
     * Constructor without id and timestamps
     */
    public Supplier(String name, String contactPerson, String email, String phone,
            String address, ContractStatus contractStatus) {
        this.name = name;
        this.contactPerson = contactPerson;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.contractStatus = contractStatus != null ? contractStatus : ContractStatus.ACTIVE;
        this.suppliedItems = new ArrayList<>();
    }

    /**
     * Add a supplied item
     */
    public void addSuppliedItem(SuppliedItem item) {
        if (this.suppliedItems == null) {
            this.suppliedItems = new ArrayList<>();
        }
        this.suppliedItems.add(item);
    }

    /**
     * Remove a supplied item by name
     */
    public boolean removeSuppliedItem(String itemName) {
        if (this.suppliedItems == null) {
            return false;
        }
        return this.suppliedItems
                .removeIf(item -> item.getItemName() != null && item.getItemName().equalsIgnoreCase(itemName));
    }

    /**
     * Get count of supplied items
     */
    public int getSuppliedItemsCount() {
        return suppliedItems != null ? suppliedItems.size() : 0;
    }

    /**
     * Check if supplier is currently active
     */
    public boolean isActive() {
        return contractStatus == ContractStatus.ACTIVE;
    }

    /**
     * Activate the supplier contract
     */
    public void activate() {
        this.contractStatus = ContractStatus.ACTIVE;
    }

    /**
     * Deactivate the supplier contract
     */
    public void deactivate() {
        this.contractStatus = ContractStatus.INACTIVE;
    }

    /**
     * Suspend the supplier contract
     */
    public void suspend() {
        this.contractStatus = ContractStatus.SUSPENDED;
    }

    /**
     * Recompute averageRating from the three dimension scores.
     * Call this whenever any dimension is updated.
     */
    public void recalculateAverageRating() {
        int count = 0;
        BigDecimal sum = BigDecimal.ZERO;
        if (qualityRating != null) {
            sum = sum.add(qualityRating);
            count++;
        }
        if (timelinessRating != null) {
            sum = sum.add(timelinessRating);
            count++;
        }
        if (priceRating != null) {
            sum = sum.add(priceRating);
            count++;
        }
        this.averageRating = count > 0
                ? sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP)
                : null;
    }
}
