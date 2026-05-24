package com.restaurant.repository;

import com.restaurant.model.Order;
import com.restaurant.model.OrderStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Order Repository
 * 
 * MongoDB repository for Order entity.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Repository
public interface OrderRepository extends MongoRepository<Order, String> {

    /**
     * Find all orders by status
     * 
     * @param status order status
     * @return list of orders
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Find orders by table number
     * 
     * @param tableNumber table number
     * @return list of orders
     */
    List<Order> findByTableNumber(Integer tableNumber);

    /**
     * Find orders by waiter
     * 
     * @param waiterUsername waiter username
     * @return list of orders
     */
    List<Order> findByWaiterUsername(String waiterUsername);

    /**
     * Find orders by status and table number
     * 
     * @param status      order status
     * @param tableNumber table number
     * @return list of orders
     */
    List<Order> findByStatusAndTableNumber(OrderStatus status, Integer tableNumber);

    /**
     * Find orders created within a date range
     * 
     * @param startDate start date
     * @param endDate   end date
     * @return list of orders
     */
    List<Order> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find orders by status and date range
     * 
     * @param status    order status
     * @param startDate start date
     * @param endDate   end date
     * @return list of orders
     */
    List<Order> findByStatusAndCreatedAtBetween(OrderStatus status, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Find orders by waiter and date range
     * 
     * @param waiterUsername waiter username
     * @param startDate      start date
     * @param endDate        end date
     * @return list of orders
     */
    List<Order> findByWaiterUsernameAndCreatedAtBetween(String waiterUsername, LocalDateTime startDate,
            LocalDateTime endDate);

    /**
     * Find all orders, ordered by creation date descending
     * 
     * @return list of orders
     */
    List<Order> findAllByOrderByCreatedAtDesc();

    /**
     * Find pending orders for a table
     * 
     * @param tableNumber table number
     * @return list of pending orders
     */
    @Query("{ 'tableNumber': ?0, 'status': { $in: ['PENDING', 'COOKING', 'SERVED'] } }")
    List<Order> findActiveOrdersByTable(Integer tableNumber);

    /**
     * Count orders by status
     * 
     * @param status order status
     * @return count of orders
     */
    long countByStatus(OrderStatus status);

    /**
     * Count active orders for a table
     * 
     * @param tableNumber table number
     * @return count of active orders
     */
    @Query(value = "{ 'tableNumber': ?0, 'status': { $in: ['PENDING', 'COOKING', 'SERVED'] } }", count = true)
    long countActiveOrdersByTable(Integer tableNumber);
}
