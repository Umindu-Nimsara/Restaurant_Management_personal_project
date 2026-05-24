package com.restaurant.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Split Order Record
 * 
 * Tracks when an order is split into multiple bills.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "split_orders")
public class SplitOrder {

    /**
     * Unique identifier
     */
    @Id
    private String id;

    /**
     * Original order ID that was split
     */
    private String originalOrderId;

    /**
     * List of new order IDs created from the split
     */
    private List<String> splitOrderIds = new ArrayList<>();

    /**
     * Number of bills created
     */
    private Integer splitCount;

    /**
     * Reason for split
     */
    private String reason;

    /**
     * Username of person who requested the split
     */
    private String requestedBy;

    /**
     * Split type: EQUAL or CUSTOM
     */
    private String splitType;

    /**
     * Timestamp when split was created
     */
    @CreatedDate
    private LocalDateTime createdAt;
}
