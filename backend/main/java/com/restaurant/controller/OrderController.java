package com.restaurant.controller;

import com.restaurant.dto.CreateOrderRequest;
import com.restaurant.dto.OrderAnalyticsResponse;
import com.restaurant.dto.SplitOrderRequest;
import com.restaurant.dto.UpdateOrderStatusRequest;
import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import com.restaurant.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Order Management Controller
 * 
 * REST API endpoints for order management.
 * 
 * Endpoints:
 * - POST /api/orders - Create new order
 * - GET /api/orders - List all orders (with filters)
 * - GET /api/orders/{id} - Get single order
 * - PUT /api/orders/{id} - Update order (PENDING only)
 * - PATCH /api/orders/{id}/status - Update order status
 * - DELETE /api/orders/{id} - Cancel/delete order
 * 
 * Access Control:
 * - Create orders: WAITER, CHEF, ADMIN
 * - View orders: WAITER, CHEF, ADMIN
 * - Update status: WAITER, CHEF, ADMIN
 * - Cancel orders: WAITER, ADMIN
 * - Delete orders: ADMIN only
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order
     * 
     * POST /api/orders
     * 
     * @param request create order request
     * @return created order
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('WAITER', 'CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/orders - Creating order for table {}", request.getTableNumber());

        try {
            // Create order from request
            Order order = new Order();
            order.setTableNumber(request.getTableNumber());
            order.setWaiterUsername(request.getWaiterUsername());
            order.setItems(request.getItems());
            order.setCustomerName(request.getCustomerName());
            order.setNotes(request.getNotes());

            // Save order
            Order createdOrder = orderService.createOrder(order);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order created successfully");
            response.put("data", createdOrder);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Failed to create order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to create order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get all orders with optional filters
     * 
     * GET
     * /api/orders?status=PENDING&tableNumber=5&startDate=2024-01-01T00:00:00&endDate=2024-12-31T23:59:59
     * 
     * @param status         filter by status (optional)
     * @param tableNumber    filter by table number (optional)
     * @param waiterUsername filter by waiter (optional)
     * @param startDate      filter by start date (optional)
     * @param endDate        filter by end date (optional)
     * @return list of orders
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('WAITER', 'CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Integer tableNumber,
            @RequestParam(required = false) String waiterUsername,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("GET /api/orders - Fetching orders with filters: status={}, table={}, waiter={}",
                status, tableNumber, waiterUsername);

        try {
            List<Order> orders;

            // Apply filters
            if (status != null && startDate != null && endDate != null) {
                orders = orderService.getOrdersByStatusAndDateRange(status, startDate, endDate);
            } else if (status != null) {
                orders = orderService.getOrdersByStatus(status);
            } else if (tableNumber != null) {
                orders = orderService.getOrdersByTableNumber(tableNumber);
            } else if (waiterUsername != null) {
                orders = orderService.getOrdersByWaiter(waiterUsername);
            } else if (startDate != null && endDate != null) {
                orders = orderService.getOrdersByDateRange(startDate, endDate);
            } else {
                orders = orderService.getAllOrders();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Orders retrieved successfully");
            response.put("data", orders);
            response.put("count", orders.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch orders: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to fetch orders");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get order by ID
     * 
     * GET /api/orders/{id}
     * 
     * @param id order ID
     * @return order details
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAITER', 'CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable String id) {
        log.info("GET /api/orders/{} - Fetching order", id);

        try {
            Order order = orderService.getOrderById(id)
                    .orElseThrow(() -> new RuntimeException("Order not found with ID: " + id));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order retrieved successfully");
            response.put("data", order);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Order not found: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", "Order not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            log.error("Failed to fetch order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to fetch order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Update order status
     * 
     * PATCH /api/orders/{id}/status
     * 
     * @param id      order ID
     * @param request status update request
     * @return updated order
     */
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('WAITER', 'CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        log.info("PATCH /api/orders/{}/status - Updating to {}", id, request.getStatus());

        try {
            Order updatedOrder = orderService.updateOrderStatus(
                    id,
                    request.getStatus(),
                    request.getChangedBy());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order status updated successfully");
            response.put("data", updatedOrder);
            response.put("previousStatus",
                    updatedOrder.getStatusHistory().size() > 0
                            ? updatedOrder.getStatusHistory().get(updatedOrder.getStatusHistory().size() - 1)
                                    .getFromStatus()
                            : null);
            response.put("currentStatus", updatedOrder.getStatus());

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            log.error("Invalid status transition: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Invalid status transition");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (RuntimeException e) {
            log.error("Order not found: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", "Order not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            log.error("Failed to update order status: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to update order status");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Update order details
     * Only PENDING orders can be modified
     * 
     * PUT /api/orders/{id}
     * 
     * @param id      order ID
     * @param updates order updates
     * @return updated order
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> updateOrder(
            @PathVariable String id,
            @Valid @RequestBody CreateOrderRequest updates) {
        log.info("PUT /api/orders/{} - Updating order", id);

        try {
            // Create order object with updates
            Order orderUpdates = new Order();
            orderUpdates.setTableNumber(updates.getTableNumber());
            orderUpdates.setItems(updates.getItems());
            orderUpdates.setCustomerName(updates.getCustomerName());
            orderUpdates.setNotes(updates.getNotes());

            Order updatedOrder = orderService.updateOrder(id, orderUpdates);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order updated successfully");
            response.put("data", updatedOrder);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            log.error("Cannot modify order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Cannot modify order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (RuntimeException e) {
            log.error("Order not found: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", "Order not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            log.error("Failed to update order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to update order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Cancel order
     * 
     * DELETE /api/orders/{id}
     * 
     * @param id          order ID
     * @param cancelledBy username of person cancelling (optional)
     * @return cancelled order
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> cancelOrder(
            @PathVariable String id,
            @RequestParam(required = false) String cancelledBy) {
        log.info("DELETE /api/orders/{} - Cancelling order", id);

        try {
            Order cancelledOrder = orderService.cancelOrder(id, cancelledBy);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order cancelled successfully");
            response.put("data", cancelledOrder);

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            log.error("Cannot cancel order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Cannot cancel order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (RuntimeException e) {
            log.error("Order not found: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", "Order not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            log.error("Failed to cancel order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to cancel order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get active orders for a table
     * 
     * GET /api/orders/table/{tableNumber}/active
     * 
     * @param tableNumber table number
     * @return list of active orders
     */
    @GetMapping("/table/{tableNumber}/active")
    @PreAuthorize("hasAnyRole('WAITER', 'CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getActiveOrdersByTable(@PathVariable Integer tableNumber) {
        log.info("GET /api/orders/table/{}/active - Fetching active orders", tableNumber);

        try {
            List<Order> activeOrders = orderService.getActiveOrdersByTable(tableNumber);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Active orders retrieved successfully");
            response.put("data", activeOrders);
            response.put("count", activeOrders.size());
            response.put("tableNumber", tableNumber);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch active orders: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to fetch active orders");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get order statistics
     * 
     * GET /api/orders/statistics
     * 
     * @return order statistics
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getOrderStatistics() {
        log.info("GET /api/orders/statistics - Fetching order statistics");

        try {
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("pending", orderService.countOrdersByStatus(OrderStatus.PENDING));
            statistics.put("cooking", orderService.countOrdersByStatus(OrderStatus.COOKING));
            statistics.put("served", orderService.countOrdersByStatus(OrderStatus.SERVED));
            statistics.put("paid", orderService.countOrdersByStatus(OrderStatus.PAID));
            statistics.put("cancelled", orderService.countOrdersByStatus(OrderStatus.CANCELLED));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Statistics retrieved successfully");
            response.put("data", statistics);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch statistics: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to fetch statistics");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Split order into multiple bills
     * 
     * POST /api/orders/{id}/split
     * 
     * @param id      order ID to split
     * @param request split configuration
     * @return list of new split orders
     */
    @PostMapping("/{id}/split")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> splitOrder(
            @PathVariable String id,
            @Valid @RequestBody SplitOrderRequest request) {
        log.info("POST /api/orders/{}/split - Splitting order", id);

        try {
            List<Order> splitOrders = orderService.splitOrder(id, request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Order split successfully");
            response.put("data", splitOrders);
            response.put("originalOrderId", id);
            response.put("splitCount", splitOrders.size());
            response.put("splitType", request.isEqualSplit() ? "EQUAL" : "CUSTOM");

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalStateException e) {
            log.error("Cannot split order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Cannot split order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (IllegalArgumentException e) {
            log.error("Invalid split request: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Invalid split request");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (RuntimeException e) {
            log.error("Order not found: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            errorResponse.put("error", "Order not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            log.error("Failed to split order: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to split order");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get order analytics
     * 
     * GET /api/orders/analytics?period=daily&date=2026-02-13
     * GET
     * /api/orders/analytics?period=weekly&startDate=2026-02-01&endDate=2026-02-14
     * 
     * @param period    analysis period (daily, weekly, monthly)
     * @param date      specific date for daily analysis (optional)
     * @param startDate start date for custom range (optional)
     * @param endDate   end date for custom range (optional)
     * @return analytics data
     */
    @GetMapping("/analytics")
    @PreAuthorize("hasAnyRole('CHEF', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getOrderAnalytics(
            @RequestParam(defaultValue = "daily") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        log.info("GET /api/orders/analytics - Period: {}, Date: {}", period, date);

        try {
            LocalDateTime analyticsStartDate;
            LocalDateTime analyticsEndDate;

            // Determine date range based on parameters
            if (startDate != null && endDate != null) {
                // Custom range
                analyticsStartDate = startDate;
                analyticsEndDate = endDate;
            } else if (date != null) {
                // Specific date - day range
                analyticsStartDate = date.atStartOfDay();
                analyticsEndDate = date.plusDays(1).atStartOfDay();
            } else {
                // Default: today
                LocalDate today = LocalDate.now();
                analyticsStartDate = today.atStartOfDay();
                analyticsEndDate = today.plusDays(1).atStartOfDay();
            }

            OrderAnalyticsResponse analytics = orderService.getOrderAnalytics(
                    period, analyticsStartDate, analyticsEndDate);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Analytics retrieved successfully");
            response.put("data", analytics);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to fetch analytics: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Failed to fetch analytics");
            errorResponse.put("error", e.getMessage());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}
