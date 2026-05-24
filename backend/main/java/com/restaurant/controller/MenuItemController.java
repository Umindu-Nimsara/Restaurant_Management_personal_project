package com.restaurant.controller;

import com.restaurant.dto.MenuItemDTO;
import com.restaurant.model.MenuCategory;
import com.restaurant.security.IsAdmin;
import com.restaurant.security.IsChef;
import com.restaurant.service.MenuItemService;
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
 * Menu Item Controller
 * 
 * REST API endpoints for menu item management.
 * 
 * Access Control:
 * - View menu: All authenticated users
 * - Create/Update menu: ADMIN, CHEF
 * - Delete menu: ADMIN only
 * - Toggle availability: ADMIN, CHEF
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
@Slf4j
public class MenuItemController {

    private final MenuItemService menuItemService;

    /**
     * Get all menu items
     * 
     * Access: All authenticated users
     * 
     * Query Parameters:
     * - category: Filter by category (optional)
     * - available: Filter by availability (optional)
     * - search: Search by name (optional)
     * 
     * @param category  Optional category filter
     * @param available Optional availability filter
     * @param search    Optional name search term
     * @return List of menu items
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllMenuItems(
            @RequestParam(required = false) MenuCategory category,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String search) {

        log.info("GET /api/menu - Category: {}, Available: {}, Search: {}", category, available, search);

        List<MenuItemDTO.Response> menuItems;

        if (search != null && !search.trim().isEmpty()) {
            // Search by name
            if (available != null && available) {
                menuItems = menuItemService.searchAvailableMenuItems(search);
            } else {
                menuItems = menuItemService.searchMenuItems(search);
            }
        } else {
            // Filter by category and/or availability
            menuItems = menuItemService.getFilteredMenuItems(category, available);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu items retrieved successfully");
        response.put("data", menuItems);
        response.put("count", menuItems.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get available menu items only
     * 
     * Access: All authenticated users
     * Convenience endpoint for public menu display
     * 
     * @return List of available menu items
     */
    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableMenuItems() {
        log.info("GET /api/menu/available");

        List<MenuItemDTO.Response> menuItems = menuItemService.getAvailableMenuItems();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Available menu items retrieved successfully");
        response.put("data", menuItems);
        response.put("count", menuItems.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get menu item by ID
     * 
     * Access: All authenticated users
     * 
     * @param id Menu item ID
     * @return Menu item details
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getMenuItemById(@PathVariable String id) {
        log.info("GET /api/menu/{}", id);

        MenuItemDTO.Response menuItem = menuItemService.getMenuItemById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu item retrieved successfully");
        response.put("data", menuItem);

        return ResponseEntity.ok(response);
    }

    /**
     * Get menu items by category
     * 
     * Access: All authenticated users
     * 
     * @param category Menu category
     * @return List of menu items in the category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getMenuItemsByCategory(@PathVariable MenuCategory category) {
        log.info("GET /api/menu/category/{}", category);

        List<MenuItemDTO.Response> menuItems = menuItemService.getMenuItemsByCategory(category);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu items retrieved successfully");
        response.put("category", category.getDisplayName());
        response.put("data", menuItems);
        response.put("count", menuItems.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Create new menu item
     * 
     * Access: ADMIN, CHEF
     * 
     * @param request Menu item request DTO
     * @return Created menu item
     */
    @PostMapping
    @IsChef // ADMIN and CHEF can create menu items
    public ResponseEntity<Map<String, Object>> createMenuItem(@Valid @RequestBody MenuItemDTO.Request request) {
        log.info("POST /api/menu - Creating menu item: {}", request.getName());

        MenuItemDTO.Response createdMenuItem = menuItemService.createMenuItem(request);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu item created successfully");
        response.put("data", createdMenuItem);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Update menu item
     * 
     * Access: ADMIN, CHEF
     * 
     * @param id      Menu item ID
     * @param request Menu item request DTO with updated data
     * @return Updated menu item
     */
    @PutMapping("/{id}")
    @IsChef // ADMIN and CHEF can update menu items
    public ResponseEntity<Map<String, Object>> updateMenuItem(
            @PathVariable String id,
            @Valid @RequestBody MenuItemDTO.Request request) {

        log.info("PUT /api/menu/{} - Updating menu item", id);

        MenuItemDTO.Response updatedMenuItem = menuItemService.updateMenuItem(id, request);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu item updated successfully");
        response.put("data", updatedMenuItem);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete menu item
     * 
     * Access: ADMIN only
     * Only administrators can permanently delete menu items
     * 
     * @param id Menu item ID
     * @return Success message
     */
    @DeleteMapping("/{id}")
    @IsAdmin // ADMIN only
    public ResponseEntity<Map<String, Object>> deleteMenuItem(@PathVariable String id) {
        log.info("DELETE /api/menu/{} - Deleting menu item", id);

        menuItemService.deleteMenuItem(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu item deleted successfully");
        response.put("id", id);

        return ResponseEntity.ok(response);
    }

    /**
     * Toggle menu item availability
     * 
     * Access: ADMIN, CHEF
     * CHEFs can mark items as unavailable when ingredients run out
     * 
     * @param id Menu item ID
     * @return Updated menu item with new availability status
     */
    @PatchMapping("/{id}/availability/toggle")
    @IsChef // ADMIN and CHEF can toggle availability
    public ResponseEntity<Map<String, Object>> toggleAvailability(@PathVariable String id) {
        log.info("PATCH /api/menu/{}/availability/toggle", id);

        MenuItemDTO.Response updatedMenuItem = menuItemService.toggleAvailability(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu item availability toggled successfully");
        response.put("data", updatedMenuItem);
        response.put("isAvailable", updatedMenuItem.getIsAvailable());

        return ResponseEntity.ok(response);
    }

    /**
     * Update menu item availability
     * 
     * Access: ADMIN, CHEF
     * 
     * @param id                 Menu item ID
     * @param availabilityUpdate Availability update DTO
     * @return Updated menu item
     */
    @PatchMapping("/{id}/availability")
    @IsChef // ADMIN and CHEF can update availability
    public ResponseEntity<Map<String, Object>> updateAvailability(
            @PathVariable String id,
            @Valid @RequestBody MenuItemDTO.AvailabilityUpdate availabilityUpdate) {

        log.info("PATCH /api/menu/{}/availability - Setting to: {}", id, availabilityUpdate.getIsAvailable());

        MenuItemDTO.Response updatedMenuItem = menuItemService.updateAvailability(id,
                availabilityUpdate.getIsAvailable());

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu item availability updated successfully");
        response.put("data", updatedMenuItem);

        return ResponseEntity.ok(response);
    }

    /**
     * Get menu statistics
     * 
     * Access: ADMIN, CHEF
     * 
     * @return Menu statistics (counts by category, availability, etc.)
     */
    @GetMapping("/statistics")
    @IsChef // ADMIN and CHEF can view statistics
    public ResponseEntity<Map<String, Object>> getMenuStatistics() {
        log.info("GET /api/menu/statistics");

        MenuItemService.MenuStatistics statistics = menuItemService.getMenuStatistics();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Menu statistics retrieved successfully");
        response.put("data", statistics);

        return ResponseEntity.ok(response);
    }

    /**
     * Search menu items
     * 
     * Access: All authenticated users
     * 
     * @param query Search term
     * @return List of menu items matching the search
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchMenuItems(@RequestParam String query) {
        log.info("GET /api/menu/search?query={}", query);

        List<MenuItemDTO.Response> menuItems = menuItemService.searchMenuItems(query);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Search completed successfully");
        response.put("query", query);
        response.put("data", menuItems);
        response.put("count", menuItems.size());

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
        log.error("Error in MenuItemController: {}", ex.getMessage());

        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", ex.getMessage());
        response.put("error", ex.getClass().getSimpleName());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
