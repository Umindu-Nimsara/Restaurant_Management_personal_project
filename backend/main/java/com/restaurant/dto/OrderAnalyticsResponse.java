package com.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Order Analytics Response DTO
 * 
 * Contains analytics data for orders including revenue, popular items, and peak
 * hours.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAnalyticsResponse {

    /**
     * Total revenue for the period
     */
    private BigDecimal totalRevenue;

    /**
     * Total number of orders
     */
    private Long totalOrders;

    /**
     * Number of completed (PAID) orders
     */
    private Long completedOrders;

    /**
     * Number of cancelled orders
     */
    private Long cancelledOrders;

    /**
     * Average order value
     */
    private BigDecimal averageOrderValue;

    /**
     * Popular items (most ordered)
     * Map: itemName -> quantity
     */
    private List<PopularItem> popularItems;

    /**
     * Peak hours (hourly order count)
     * Map: hour -> orderCount
     */
    private Map<Integer, Long> peakHours;

    /**
     * Daily revenue breakdown
     * Map: date -> revenue
     */
    private Map<String, BigDecimal> dailyRevenue;

    /**
     * Weekly revenue breakdown
     * Map: week -> revenue
     */
    private Map<String, BigDecimal> weeklyRevenue;

    /**
     * Monthly revenue breakdown
     * Map: month -> revenue
     */
    private Map<String, BigDecimal> monthlyRevenue;

    /**
     * Analysis period
     */
    private String period;

    /**
     * Start date of analysis
     */
    private String startDate;

    /**
     * End date of analysis
     */
    private String endDate;

    /**
     * Popular Item DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PopularItem {
        private String itemName;
        private String menuItemId;
        private Long totalQuantity;
        private BigDecimal totalRevenue;
        private Long orderCount;
    }
}
