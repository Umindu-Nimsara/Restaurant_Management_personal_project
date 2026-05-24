package com.restaurant.controller;

import com.restaurant.model.ComboMeal;
import com.restaurant.security.IsAdmin;
import com.restaurant.security.IsChef;
import com.restaurant.service.ComboMealService;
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
 * ComboMeal Controller
 * 
 * REST API endpoints for combo/set meal management.
 * 
 * Access Control:
 * - View combos: All authenticated users
 * - Create/Update combos: ADMIN, CHEF
 * - Delete combos: ADMIN only
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/combos")
@RequiredArgsConstructor
@Slf4j
public class ComboMealController {

    private final ComboMealService comboMealService;

    /**
     * Get all combo meals
     * 
     * Access: All authenticated users
     * 
     * @return List of all combos
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllComboMeals() {
        log.info("GET /api/combos");

        List<ComboMeal> combos = comboMealService.getAllComboMeals();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo meals retrieved successfully");
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get available combo meals
     * 
     * Access: All authenticated users
     * 
     * @return List of available combos
     */
    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableComboMeals() {
        log.info("GET /api/combos/available");

        List<ComboMeal> combos = comboMealService.getAvailableComboMeals();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Available combo meals retrieved successfully");
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get combo meal by ID
     * 
     * Access: All authenticated users
     * 
     * @param id Combo meal ID
     * @return Combo meal details
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getComboMealById(@PathVariable String id) {
        log.info("GET /api/combos/{}", id);

        ComboMeal combo = comboMealService.getComboMealById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo meal retrieved successfully");
        response.put("data", combo);
        // Include calculated fields in response
        response.put("individualTotal", combo.getIndividualTotal());
        response.put("savings", combo.getSavings());
        response.put("savingsPercentage", combo.getSavingsPercentage());

        return ResponseEntity.ok(response);
    }

    /**
     * Create new combo meal
     * 
     * Access: ADMIN, CHEF
     * 
     * @param comboMeal Combo meal to create
     * @return Created combo meal
     */
    @PostMapping
    @IsChef
    public ResponseEntity<Map<String, Object>> createComboMeal(@Valid @RequestBody ComboMeal comboMeal) {
        log.info("POST /api/combos - Creating combo: {}", comboMeal.getName());

        ComboMeal createdCombo = comboMealService.createComboMeal(comboMeal);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo meal created successfully");
        response.put("data", createdCombo);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update combo meal
     * 
     * Access: ADMIN, CHEF
     * 
     * @param id        Combo meal ID
     * @param comboMeal Updated combo meal data
     * @return Updated combo meal
     */
    @PutMapping("/{id}")
    @IsChef
    public ResponseEntity<Map<String, Object>> updateComboMeal(
            @PathVariable String id,
            @Valid @RequestBody ComboMeal comboMeal) {

        log.info("PUT /api/combos/{} - Updating combo", id);

        ComboMeal updatedCombo = comboMealService.updateComboMeal(id, comboMeal);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo meal updated successfully");
        response.put("data", updatedCombo);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete combo meal
     * 
     * Access: ADMIN only
     * 
     * @param id Combo meal ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    @IsAdmin
    public ResponseEntity<Map<String, Object>> deleteComboMeal(@PathVariable String id) {
        log.info("DELETE /api/combos/{}", id);

        comboMealService.deleteComboMeal(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo meal deleted successfully");
        response.put("id", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Toggle combo availability
     * 
     * Access: ADMIN, CHEF
     * 
     * @param id Combo meal ID
     * @return Updated combo meal
     */
    @PatchMapping("/{id}/availability/toggle")
    @IsChef
    public ResponseEntity<Map<String, Object>> toggleAvailability(@PathVariable String id) {
        log.info("PATCH /api/combos/{}/availability/toggle", id);

        ComboMeal updatedCombo = comboMealService.toggleAvailability(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo availability toggled successfully");
        response.put("data", updatedCombo);
        response.put("isAvailable", updatedCombo.getIsAvailable());

        return ResponseEntity.ok(response);
    }

    /**
     * Search combo meals by name
     * 
     * Access: All authenticated users
     * 
     * @param query Search term
     * @return List of matching combos
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchComboMeals(@RequestParam String query) {
        log.info("GET /api/combos/search?query={}", query);

        List<ComboMeal> combos = comboMealService.searchComboMeals(query);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Search completed successfully");
        response.put("query", query);
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get combos by category
     * 
     * Access: All authenticated users
     * 
     * @param category Combo category
     * @return List of combos in category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getCombosByCategory(@PathVariable String category) {
        log.info("GET /api/combos/category/{}", category);

        List<ComboMeal> combos = comboMealService.getCombosByCategory(category);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combos retrieved successfully");
        response.put("category", category);
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get currently valid combos
     * 
     * Access: All authenticated users
     * 
     * @return List of valid combos
     */
    @GetMapping("/valid")
    public ResponseEntity<Map<String, Object>> getValidCombos() {
        log.info("GET /api/combos/valid");

        List<ComboMeal> combos = comboMealService.getValidCombos();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Valid combos retrieved successfully");
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get combos containing a specific menu item
     * 
     * Access: ADMIN, CHEF
     * 
     * @param menuItemId Menu item ID
     * @return List of combos containing the item
     */
    @GetMapping("/menu-item/{menuItemId}")
    @IsChef
    public ResponseEntity<Map<String, Object>> getCombosByMenuItem(@PathVariable String menuItemId) {
        log.info("GET /api/combos/menu-item/{}", menuItemId);

        List<ComboMeal> combos = comboMealService.getCombosByMenuItem(menuItemId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combos retrieved successfully");
        response.put("menuItemId", menuItemId);
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get combos expiring soon
     * 
     * Access: ADMIN, CHEF
     * 
     * @return List of expiring combos
     */
    @GetMapping("/expiring-soon")
    @IsChef
    public ResponseEntity<Map<String, Object>> getExpiringSoon() {
        log.info("GET /api/combos/expiring-soon");

        List<ComboMeal> combos = comboMealService.getExpiringSoon();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Expiring combos retrieved successfully");
        response.put("data", combos);
        response.put("count", combos.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get combo statistics
     * 
     * Access: ADMIN, CHEF
     * 
     * @return Combo statistics
     */
    @GetMapping("/statistics")
    @IsChef
    public ResponseEntity<Map<String, Object>> getComboStatistics() {
        log.info("GET /api/combos/statistics");

        ComboMealService.ComboStatistics statistics = comboMealService.getComboStatistics();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Combo statistics retrieved successfully");
        response.put("data", statistics);

        return ResponseEntity.ok(response);
    }

    /**
     * Global exception handler for this controller
     * 
     * @param ex Exception thrown
     * @return Error response
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        log.error("Error in ComboMealController: {}", ex.getMessage());

        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        response.put("error", ex.getClass().getSimpleName());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
