package com.restaurant.controller;

import com.restaurant.model.Ingredient;
import com.restaurant.model.StockAdjustment;
import com.restaurant.security.IsAdmin;
import com.restaurant.security.IsChef;
import com.restaurant.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Inventory Controller
 * 
 * REST API endpoints for inventory management.
 * 
 * Access Control:
 * - View inventory: All authenticated users
 * - Create/Update inventory: ADMIN, CHEF
 * - Delete inventory: ADMIN only
 * - Adjust stock: ADMIN, CHEF
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * Get all ingredients
     * 
     * Access: All authenticated users
     * 
     * @return List of all ingredients
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllIngredients() {
        log.info("GET /api/inventory");

        List<Ingredient> ingredients = inventoryService.getAllIngredients();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Ingredients retrieved successfully");
        response.put("data", ingredients);
        response.put("count", ingredients.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get ingredient by ID
     * 
     * Access: All authenticated users
     * 
     * @param id Ingredient ID
     * @return Ingredient details
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getIngredientById(@PathVariable String id) {
        log.info("GET /api/inventory/{}", id);

        Ingredient ingredient = inventoryService.getIngredientById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Ingredient retrieved successfully");
        response.put("data", ingredient);
        response.put("stockStatus", ingredient.getStockStatus());
        response.put("isLowStock", ingredient.isLowStock());
        response.put("isExpired", ingredient.isExpired());
        response.put("isExpiringSoon", ingredient.isExpiringSoon(7));
        response.put("daysUntilExpiry", ingredient.getDaysUntilExpiry());

        return ResponseEntity.ok(response);
    }

    /**
     * Get low-stock items
     * Items where quantity < minimumLevel
     * 
     * Access: All authenticated users
     * 
     * @return List of low-stock ingredients
     */
    @GetMapping("/low-stock")
    public ResponseEntity<Map<String, Object>> getLowStockItems() {
        log.info("GET /api/inventory/low-stock");

        List<Ingredient> lowStockItems = inventoryService.getLowStockItems();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Low-stock items retrieved successfully");
        response.put("data", lowStockItems);
        response.put("count", lowStockItems.size());
        response.put("alert", lowStockItems.size() > 0 ? "WARNING: Low stock items detected" : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Get items expiring within specified days (default 7)
     * 
     * Access: All authenticated users
     * 
     * @param days Number of days (default: 7)
     * @return List of expiring ingredients
     */
    @GetMapping("/expiring")
    public ResponseEntity<Map<String, Object>> getExpiringItems(
            @RequestParam(defaultValue = "7") int days) {
        log.info("GET /api/inventory/expiring?days={}", days);

        List<Ingredient> expiringItems = inventoryService.getExpiringItems(days);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", String.format("Items expiring within %d days retrieved successfully", days));
        response.put("data", expiringItems);
        response.put("count", expiringItems.size());
        response.put("days", days);
        response.put("alert",
                expiringItems.size() > 0 ? String.format("WARNING: %d items expiring soon", expiringItems.size())
                        : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Get expired items
     * 
     * Access: All authenticated users
     * 
     * @return List of expired ingredients
     */
    @GetMapping("/expired")
    public ResponseEntity<Map<String, Object>> getExpiredItems() {
        log.info("GET /api/inventory/expired");

        List<Ingredient> expiredItems = inventoryService.getExpiredItems();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Expired items retrieved successfully");
        response.put("data", expiredItems);
        response.put("count", expiredItems.size());
        response.put("alert", expiredItems.size() > 0 ? "CRITICAL: Expired items found - remove immediately" : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Get critical items (low stock AND expiring soon)
     * 
     * Access: ADMIN, CHEF
     * 
     * @param days Days threshold for expiry (default: 7)
     * @return List of critical ingredients
     */
    @GetMapping("/critical")
    @IsChef
    public ResponseEntity<Map<String, Object>> getCriticalItems(
            @RequestParam(defaultValue = "7") int days) {
        log.info("GET /api/inventory/critical?days={}", days);

        List<Ingredient> criticalItems = inventoryService.getCriticalItems(days);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Critical items retrieved successfully");
        response.put("data", criticalItems);
        response.put("count", criticalItems.size());
        response.put("alert", criticalItems.size() > 0 ? "URGENT: Items are both low stock AND expiring soon" : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Search ingredients by name
     * 
     * Access: All authenticated users
     * 
     * @param query Search term
     * @return List of matching ingredients
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchIngredients(@RequestParam String query) {
        log.info("GET /api/inventory/search?query={}", query);

        List<Ingredient> ingredients = inventoryService.searchIngredients(query);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Search completed successfully");
        response.put("query", query);
        response.put("data", ingredients);
        response.put("count", ingredients.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get ingredients by category
     * 
     * Access: All authenticated users
     * 
     * @param category Category name
     * @return List of ingredients in category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getIngredientsByCategory(@PathVariable String category) {
        log.info("GET /api/inventory/category/{}", category);

        List<Ingredient> ingredients = inventoryService.getIngredientsByCategory(category);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Ingredients retrieved successfully");
        response.put("category", category);
        response.put("data", ingredients);
        response.put("count", ingredients.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get inventory statistics
     * 
     * Access: ADMIN, CHEF
     * 
     * @return Inventory statistics
     */
    @GetMapping("/statistics")
    @IsChef
    public ResponseEntity<Map<String, Object>> getStatistics() {
        log.info("GET /api/inventory/statistics");

        InventoryService.InventoryStatistics stats = inventoryService.getInventoryStatistics();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Inventory statistics retrieved successfully");
        response.put("data", stats);

        return ResponseEntity.ok(response);
    }

    /**
     * Create new ingredient
     * 
     * Access: ADMIN, CHEF
     * 
     * @param ingredient Ingredient to create
     * @return Created ingredient
     */
    @PostMapping
    @IsChef
    public ResponseEntity<Map<String, Object>> createIngredient(@Valid @RequestBody Ingredient ingredient) {
        log.info("POST /api/inventory - Creating ingredient: {}", ingredient.getName());

        Ingredient created = inventoryService.createIngredient(ingredient);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Ingredient created successfully");
        response.put("data", created);

        if (created.isLowStock()) {
            response.put("warning", "Item is below minimum stock level");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update ingredient
     * 
     * Access: ADMIN, CHEF
     * 
     * @param id         Ingredient ID
     * @param ingredient Updated ingredient data
     * @return Updated ingredient
     */
    @PutMapping("/{id}")
    @IsChef
    public ResponseEntity<Map<String, Object>> updateIngredient(
            @PathVariable String id,
            @Valid @RequestBody Ingredient ingredient) {
        log.info("PUT /api/inventory/{} - Updating ingredient", id);

        Ingredient updated = inventoryService.updateIngredient(id, ingredient);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Ingredient updated successfully");
        response.put("data", updated);

        if (updated.isLowStock()) {
            response.put("warning", "Item is below minimum stock level");
        }
        if (updated.isExpiringSoon(7)) {
            response.put("warning", "Item is expiring soon");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Delete ingredient
     * 
     * Access: ADMIN only
     * 
     * @param id Ingredient ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    @IsAdmin
    public ResponseEntity<Map<String, Object>> deleteIngredient(@PathVariable String id) {
        log.info("DELETE /api/inventory/{} - Deleting ingredient", id);

        inventoryService.deleteIngredient(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Ingredient deleted successfully");
        response.put("id", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Adjust stock quantity
     * 
     * Access: ADMIN, CHEF
     * 
     * Request Body:
     * {
     * "type": "ADDITION" | "REMOVAL" | "CORRECTION",
     * "quantity": 10.5,
     * "reason": "Received delivery",
     * "adjustedBy": "admin"
     * }
     * 
     * @param id      Ingredient ID
     * @param request Stock adjustment request
     * @return Updated ingredient
     */
    @PatchMapping("/{id}/adjust-stock")
    @IsChef
    public ResponseEntity<Map<String, Object>> adjustStock(
            @PathVariable String id,
            @RequestBody StockAdjustmentRequest request) {
        log.info("PATCH /api/inventory/{}/adjust-stock - Type: {}, Quantity: {}",
                id, request.getType(), request.getQuantity());

        Ingredient updated = inventoryService.adjustStock(
                id,
                request.getType(),
                request.getQuantity(),
                request.getReason(),
                request.getAdjustedBy());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Stock adjusted successfully");
        response.put("data", updated);
        response.put("adjustmentType", request.getType());
        response.put("quantityChanged", request.getQuantity());

        if (updated.isLowStock()) {
            response.put("warning", "Item is now below minimum stock level");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get stock adjustment history
     * 
     * Access: ADMIN, CHEF
     * 
     * @param id Ingredient ID
     * @return List of stock adjustments
     */
    @GetMapping("/{id}/stock-history")
    @IsChef
    public ResponseEntity<Map<String, Object>> getStockHistory(@PathVariable String id) {
        log.info("GET /api/inventory/{}/stock-history", id);

        List<StockAdjustment> history = inventoryService.getStockHistory(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Stock history retrieved successfully");
        response.put("data", history);
        response.put("count", history.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Record waste for an ingredient
     * 
     * Access: ADMIN, CHEF
     * 
     * Request Body:
     * {
     * "ingredientId": "id123",
     * "type": "SPOILAGE" | "DAMAGE" | "SPILLAGE" | "OVER_PREP" | "QUALITY" |
     * "OTHER",
     * "quantity": 2.5,
     * "reason": "Item spoiled",
     * "reportedBy": "chef_john",
     * "notes": "Found during inspection"
     * }
     * 
     * @param request Waste record request
     * @return Updated ingredient
     */
    @PostMapping("/waste")
    @IsChef
    public ResponseEntity<Map<String, Object>> recordWaste(@RequestBody WasteRecordRequest request) {
        log.info("POST /api/inventory/waste - Ingredient: {}, Type: {}, Quantity: {}",
                request.getIngredientId(), request.getType(), request.getQuantity());

        Ingredient updated = inventoryService.recordWaste(
                request.getIngredientId(),
                request.getType(),
                request.getQuantity(),
                request.getReason(),
                request.getReportedBy(),
                request.getNotes());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Waste recorded successfully");
        response.put("data", updated);
        response.put("wasteType", request.getType());
        response.put("quantityWasted", request.getQuantity());
        response.put("totalWaste", updated.getTotalWaste());
        response.put("totalWasteCost", updated.getTotalWasteCost());

        if (updated.isLowStock()) {
            response.put("warning", "Item is now below minimum stock level after waste");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get monthly stock usage report
     * 
     * Access: ADMIN, CHEF
     * 
     * @param month Month (1-12)
     * @param year  Year
     * @return Monthly report with usage and wastage statistics
     */
    @GetMapping("/reports/monthly")
    @IsChef
    public ResponseEntity<Map<String, Object>> getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year) {
        log.info("GET /api/inventory/reports/monthly?month={}&year={}", month, year);

        InventoryService.MonthlyReport report = inventoryService.getMonthlyReport(month, year);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", String.format("Monthly report for %d/%d generated successfully", month, year));
        response.put("data", report);

        return ResponseEntity.ok(response);
    }

    /**
     * Stock Adjustment Request DTO
     */
    @lombok.Data
    public static class StockAdjustmentRequest {
        @jakarta.validation.constraints.NotNull(message = "Adjustment type is required")
        private StockAdjustment.AdjustmentType type;

        @jakarta.validation.constraints.NotNull(message = "Quantity is required")
        @jakarta.validation.constraints.DecimalMin(value = "0.0", message = "Quantity cannot be negative")
        private Double quantity;

        private String reason;

        @jakarta.validation.constraints.NotBlank(message = "Adjusted by is required")
        private String adjustedBy;
    }

    /**
     * Waste Record Request DTO
     */
    @lombok.Data
    public static class WasteRecordRequest {
        @jakarta.validation.constraints.NotBlank(message = "Ingredient ID is required")
        private String ingredientId;

        @jakarta.validation.constraints.NotNull(message = "Waste type is required")
        private com.restaurant.model.WasteRecord.WasteType type;

        @jakarta.validation.constraints.NotNull(message = "Quantity is required")
        @jakarta.validation.constraints.DecimalMin(value = "0.01", message = "Quantity must be greater than 0")
        private Double quantity;

        @jakarta.validation.constraints.NotBlank(message = "Reason is required")
        private String reason;

        @jakarta.validation.constraints.NotBlank(message = "Reported by is required")
        private String reportedBy;

        private String notes;
    }

    /**
     * Global exception handler for this controller
     * 
     * @param ex Exception thrown
     * @return Error response
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        log.error("Error in InventoryController: {}", ex.getMessage());

        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        response.put("error", ex.getClass().getSimpleName());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
