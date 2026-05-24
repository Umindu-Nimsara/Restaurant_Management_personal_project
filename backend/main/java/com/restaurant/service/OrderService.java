package com.restaurant.service;

import com.restaurant.dto.OrderAnalyticsResponse;
import com.restaurant.dto.SplitOrderRequest;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.OrderStatus;
import com.restaurant.model.SplitOrder;
import com.restaurant.repository.OrderRepository;
import com.restaurant.repository.SplitOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Order Service
 * 
 * Business logic for order management.
 * 
 * Features:
 * - Create and manage orders
 * - Status transition validation
 * - Total amount calculation
 * - Order filtering and search
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final SplitOrderRepository splitOrderRepository;

    /**
     * Create a new order
     * 
     * @param order the order to create
     * @return created order
     */
    @Transactional
    public Order createOrder(Order order) {
        log.info("Creating new order for table {}", order.getTableNumber());

        // Set initial status
        order.setStatus(OrderStatus.PENDING);

        // Calculate total amount
        order.calculateTotalAmount();

        // Set timestamps
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully with ID: {}", savedOrder.getId());

        return savedOrder;
    }

    /**
     * Get all orders
     * 
     * @return list of all orders
     */
    public List<Order> getAllOrders() {
        log.debug("Fetching all orders");
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Get order by ID
     * 
     * @param id order ID
     * @return order if found
     */
    public Optional<Order> getOrderById(String id) {
        log.debug("Fetching order by ID: {}", id);
        return orderRepository.findById(id);
    }

    /**
     * Get orders by status
     * 
     * @param status order status
     * @return list of orders
     */
    public List<Order> getOrdersByStatus(OrderStatus status) {
        log.debug("Fetching orders by status: {}", status);
        return orderRepository.findByStatus(status);
    }

    /**
     * Get orders by table number
     * 
     * @param tableNumber table number
     * @return list of orders
     */
    public List<Order> getOrdersByTableNumber(Integer tableNumber) {
        log.debug("Fetching orders for table: {}", tableNumber);
        return orderRepository.findByTableNumber(tableNumber);
    }

    /**
     * Get orders by waiter
     * 
     * @param waiterUsername waiter username
     * @return list of orders
     */
    public List<Order> getOrdersByWaiter(String waiterUsername) {
        log.debug("Fetching orders for waiter: {}", waiterUsername);
        return orderRepository.findByWaiterUsername(waiterUsername);
    }

    /**
     * Get orders by date range
     * 
     * @param startDate start date
     * @param endDate   end date
     * @return list of orders
     */
    public List<Order> getOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Fetching orders between {} and {}", startDate, endDate);
        return orderRepository.findByCreatedAtBetween(startDate, endDate);
    }

    /**
     * Get orders by status and date range
     * 
     * @param status    order status
     * @param startDate start date
     * @param endDate   end date
     * @return list of orders
     */
    public List<Order> getOrdersByStatusAndDateRange(OrderStatus status, LocalDateTime startDate,
            LocalDateTime endDate) {
        log.debug("Fetching orders with status {} between {} and {}", status, startDate, endDate);
        return orderRepository.findByStatusAndCreatedAtBetween(status, startDate, endDate);
    }

    /**
     * Update order status
     * 
     * @param id        order ID
     * @param newStatus new status
     * @param changedBy username of person changing status
     * @return updated order
     * @throws IllegalStateException if transition is not allowed
     * @throws RuntimeException      if order not found
     */
    @Transactional
    public Order updateOrderStatus(String id, OrderStatus newStatus, String changedBy) {
        log.info("Updating order {} status to {}", id, newStatus);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));

        // Validate status transition
        if (!order.getStatus().canTransitionTo(newStatus)) {
            String errorMsg = String.format(
                    "Invalid status transition from %s to %s for order %s",
                    order.getStatus(), newStatus, id);
            log.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        // Update status with history tracking
        order.updateStatus(newStatus, changedBy);
        order.setUpdatedAt(LocalDateTime.now());

        Order updatedOrder = orderRepository.save(order);
        log.info("Order {} status updated to {}", id, newStatus);

        return updatedOrder;
    }

    /**
     * Update order details
     * Only allowed for PENDING orders
     * 
     * @param id      order ID
     * @param updates order with updated details
     * @return updated order
     * @throws IllegalStateException if order cannot be modified
     * @throws RuntimeException      if order not found
     */
    @Transactional
    public Order updateOrder(String id, Order updates) {
        log.info("Updating order: {}", id);

        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));

        // Check if order can be modified
        if (!existingOrder.canBeModified()) {
            String errorMsg = String.format(
                    "Cannot modify order %s with status %s. Only PENDING orders can be modified.",
                    id, existingOrder.getStatus());
            log.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        // Update allowed fields
        if (updates.getTableNumber() != null) {
            existingOrder.setTableNumber(updates.getTableNumber());
        }

        if (updates.getItems() != null && !updates.getItems().isEmpty()) {
            existingOrder.setItems(updates.getItems());
            existingOrder.calculateTotalAmount();
        }

        if (updates.getCustomerName() != null) {
            existingOrder.setCustomerName(updates.getCustomerName());
        }

        if (updates.getNotes() != null) {
            existingOrder.setNotes(updates.getNotes());
        }

        existingOrder.setUpdatedAt(LocalDateTime.now());

        Order updatedOrder = orderRepository.save(existingOrder);
        log.info("Order {} updated successfully", id);

        return updatedOrder;
    }

    /**
     * Cancel order
     * Only PENDING or COOKING orders can be cancelled
     * 
     * @param id          order ID
     * @param cancelledBy username of person cancelling
     * @return cancelled order
     * @throws IllegalStateException if order cannot be cancelled
     * @throws RuntimeException      if order not found
     */
    @Transactional
    public Order cancelOrder(String id, String cancelledBy) {
        log.info("Cancelling order: {}", id);

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));

        // Check if order can be cancelled
        if (!order.canBeCancelled()) {
            String errorMsg = String.format(
                    "Cannot cancel order %s with status %s. Only PENDING or COOKING orders can be cancelled.",
                    id, order.getStatus());
            log.error(errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        // Update status to CANCELLED
        order.updateStatus(OrderStatus.CANCELLED, cancelledBy);
        order.setUpdatedAt(LocalDateTime.now());

        Order cancelledOrder = orderRepository.save(order);
        log.info("Order {} cancelled successfully", id);

        return cancelledOrder;
    }

    /**
     * Delete order
     * Hard delete from database
     * 
     * @param id order ID
     */
    @Transactional
    public void deleteOrder(String id) {
        log.info("Deleting order: {}", id);

        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found with ID: " + id);
        }

        orderRepository.deleteById(id);
        log.info("Order {} deleted successfully", id);
    }

    /**
     * Get active orders for a table
     * 
     * @param tableNumber table number
     * @return list of active orders
     */
    public List<Order> getActiveOrdersByTable(Integer tableNumber) {
        log.debug("Fetching active orders for table: {}", tableNumber);
        return orderRepository.findActiveOrdersByTable(tableNumber);
    }

    /**
     * Count orders by status
     * 
     * @param status order status
     * @return count of orders
     */
    public long countOrdersByStatus(OrderStatus status) {
        return orderRepository.countByStatus(status);
    }

    /**
     * Check if table has active orders
     * 
     * @param tableNumber table number
     * @return true if table has active orders
     */
    public boolean tableHasActiveOrders(Integer tableNumber) {
        return orderRepository.countActiveOrdersByTable(tableNumber) > 0;
    }

    /**
     * Split order into multiple bills
     * 
     * Supports two modes:
     * 1. Equal split: Divides total amount equally
     * 2. Custom split: Assigns specific items to each bill
     * 
     * @param orderId order ID to split
     * @param request split request with configuration
     * @return list of new split orders
     */
    @Transactional
    public List<Order> splitOrder(String orderId, SplitOrderRequest request) {
        log.info("Splitting order {} - Mode: {}", orderId,
                request.isEqualSplit() ? "EQUAL" : "CUSTOM");

        // Validate request
        request.validate();

        // Get original order
        Order originalOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));

        // Check if already split
        if (splitOrderRepository.existsByOriginalOrderId(orderId)) {
            throw new IllegalStateException("Order has already been split");
        }

        // Check if order can be split (only PENDING status)
        if (originalOrder.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING orders can be split. Current status: " + originalOrder.getStatus());
        }

        List<Order> splitOrders = new ArrayList<>();

        if (request.isEqualSplit()) {
            // Equal split mode
            splitOrders = createEqualSplitOrders(originalOrder, request.getSplitCount());
        } else if (request.isCustomSplit()) {
            // Custom split mode
            splitOrders = createCustomSplitOrders(originalOrder, request.getItemGroups());
        }

        // Save split orders
        splitOrders = splitOrders.stream()
                .map(orderRepository::save)
                .collect(Collectors.toList());

        // Create split record
        SplitOrder splitRecord = new SplitOrder();
        splitRecord.setOriginalOrderId(orderId);
        splitRecord.setSplitOrderIds(
                splitOrders.stream().map(Order::getId).collect(Collectors.toList()));
        splitRecord.setSplitCount(splitOrders.size());
        splitRecord.setSplitType(request.isEqualSplit() ? "EQUAL" : "CUSTOM");
        splitRecord.setReason(request.getReason());
        splitRecord.setRequestedBy(request.getRequestedBy());
        splitRecord.setCreatedAt(LocalDateTime.now());
        splitOrderRepository.save(splitRecord);

        // Cancel original order
        originalOrder.updateStatus(OrderStatus.CANCELLED, request.getRequestedBy());
        String existingNotes = originalOrder.getNotes() != null ? originalOrder.getNotes() : "";
        originalOrder.setNotes(existingNotes + " [SPLIT INTO " + splitOrders.size() + " BILLS]");
        orderRepository.save(originalOrder);

        log.info("Order {} split into {} bills", orderId, splitOrders.size());
        return splitOrders;
    }

    /**
     * Create equal split orders
     */
    private List<Order> createEqualSplitOrders(Order originalOrder, int splitCount) {
        List<Order> splitOrders = new ArrayList<>();
        BigDecimal splitAmount = originalOrder.getTotalAmount()
                .divide(BigDecimal.valueOf(splitCount), 2, RoundingMode.HALF_UP);

        for (int i = 0; i < splitCount; i++) {
            Order splitOrder = new Order();
            splitOrder.setTableNumber(originalOrder.getTableNumber());
            splitOrder.setWaiterUsername(originalOrder.getWaiterUsername());
            splitOrder.setCustomerName(originalOrder.getCustomerName());
            splitOrder.setStatus(OrderStatus.PENDING);
            splitOrder.setTotalAmount(splitAmount);
            splitOrder.setItems(new ArrayList<>()); // Empty items for equal split
            splitOrder.setNotes("Split " + (i + 1) + "/" + splitCount + " from order " + originalOrder.getId());
            splitOrder.setCreatedAt(LocalDateTime.now());
            splitOrder.setUpdatedAt(LocalDateTime.now());
            splitOrders.add(splitOrder);
        }

        return splitOrders;
    }

    /**
     * Create custom split orders
     */
    private List<Order> createCustomSplitOrders(Order originalOrder, List<List<OrderItem>> itemGroups) {
        List<Order> splitOrders = new ArrayList<>();

        for (int i = 0; i < itemGroups.size(); i++) {
            List<OrderItem> items = itemGroups.get(i);

            Order splitOrder = new Order();
            splitOrder.setTableNumber(originalOrder.getTableNumber());
            splitOrder.setWaiterUsername(originalOrder.getWaiterUsername());
            splitOrder.setCustomerName(originalOrder.getCustomerName());
            splitOrder.setStatus(OrderStatus.PENDING);
            splitOrder.setItems(items);
            splitOrder.calculateTotalAmount();
            splitOrder.setNotes("Split " + (i + 1) + "/" + itemGroups.size() + " from order " + originalOrder.getId());
            splitOrder.setCreatedAt(LocalDateTime.now());
            splitOrder.setUpdatedAt(LocalDateTime.now());
            splitOrders.add(splitOrder);
        }

        return splitOrders;
    }

    /**
     * Get order analytics for a period
     * 
     * @param period    analysis period (daily, weekly, monthly)
     * @param startDate start date
     * @param endDate   end date
     * @return analytics data
     */
    public OrderAnalyticsResponse getOrderAnalytics(String period, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Generating order analytics for period: {} from {} to {}", period, startDate, endDate);

        // Get all orders in the date range
        List<Order> orders = orderRepository.findByCreatedAtBetween(startDate, endDate);

        // Filter paid orders for revenue calculation
        List<Order> paidOrders = orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.PAID)
                .collect(Collectors.toList());

        // Calculate total revenue
        BigDecimal totalRevenue = paidOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate average order value
        BigDecimal averageOrderValue = paidOrders.isEmpty() ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(paidOrders.size()), 2, RoundingMode.HALF_UP);

        // Count orders by status
        long totalOrders = orders.size();
        long completedOrders = orders.stream().filter(o -> o.getStatus() == OrderStatus.PAID).count();
        long cancelledOrders = orders.stream().filter(o -> o.getStatus() == OrderStatus.CANCELLED).count();

        // Get popular items
        List<OrderAnalyticsResponse.PopularItem> popularItems = calculatePopularItems(paidOrders);

        // Get peak hours
        Map<Integer, Long> peakHours = calculatePeakHours(orders);

        // Get revenue breakdown by period
        Map<String, BigDecimal> revenueBreakdown = calculateRevenueBreakdown(paidOrders, period);

        // Build response
        OrderAnalyticsResponse.OrderAnalyticsResponseBuilder builder = OrderAnalyticsResponse.builder()
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .averageOrderValue(averageOrderValue)
                .popularItems(popularItems)
                .peakHours(peakHours)
                .period(period)
                .startDate(startDate.toString())
                .endDate(endDate.toString());

        // Add period-specific breakdown
        switch (period.toLowerCase()) {
            case "daily":
                builder.dailyRevenue(revenueBreakdown);
                break;
            case "weekly":
                builder.weeklyRevenue(revenueBreakdown);
                break;
            case "monthly":
                builder.monthlyRevenue(revenueBreakdown);
                break;
        }

        return builder.build();
    }

    /**
     * Calculate popular items
     */
    private List<OrderAnalyticsResponse.PopularItem> calculatePopularItems(List<Order> orders) {
        Map<String, OrderAnalyticsResponse.PopularItem> itemMap = new HashMap<>();

        for (Order order : orders) {
            if (order.getItems() == null)
                continue;

            for (OrderItem item : order.getItems()) {
                String itemName = item.getMenuItemName();

                itemMap.putIfAbsent(itemName, OrderAnalyticsResponse.PopularItem.builder()
                        .itemName(itemName)
                        .menuItemId(item.getMenuItemId())
                        .totalQuantity(0L)
                        .totalRevenue(BigDecimal.ZERO)
                        .orderCount(0L)
                        .build());

                OrderAnalyticsResponse.PopularItem popularItem = itemMap.get(itemName);
                popularItem.setTotalQuantity(popularItem.getTotalQuantity() + item.getQuantity());
                popularItem.setTotalRevenue(popularItem.getTotalRevenue().add(item.getSubtotal()));
                popularItem.setOrderCount(popularItem.getOrderCount() + 1);
            }
        }

        // Sort by total quantity and return top 10
        return itemMap.values().stream()
                .sorted((a, b) -> Long.compare(b.getTotalQuantity(), a.getTotalQuantity()))
                .limit(10)
                .collect(Collectors.toList());
    }

    /**
     * Calculate peak hours
     */
    private Map<Integer, Long> calculatePeakHours(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreatedAt().getHour(),
                        Collectors.counting()));
    }

    /**
     * Calculate revenue breakdown by period
     */
    private Map<String, BigDecimal> calculateRevenueBreakdown(List<Order> orders, String period) {
        DateTimeFormatter formatter;

        switch (period.toLowerCase()) {
            case "daily":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                break;
            case "weekly":
                formatter = DateTimeFormatter.ofPattern("yyyy-'W'ww");
                break;
            case "monthly":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                break;
            default:
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        }

        Map<String, BigDecimal> breakdown = new TreeMap<>();

        for (Order order : orders) {
            String key = order.getCreatedAt().format(formatter);
            breakdown.merge(key, order.getTotalAmount(), BigDecimal::add);
        }

        return breakdown;
    }
}
