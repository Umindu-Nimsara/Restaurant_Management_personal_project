package com.restaurant.service;

import com.restaurant.dto.MenuItemDTO;
import com.restaurant.model.MenuItem;
import com.restaurant.model.MenuCategory;
import com.restaurant.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Menu Item Service
 * 
 * Business logic layer for menu item management.
 * Handles CRUD operations, search, and filtering.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final ModelMapper modelMapper;

    /**
     * Get all menu items
     * 
     * @return List of all menu items
     */
    public List<MenuItemDTO.Response> getAllMenuItems() {
        log.info("Fetching all menu items");
        List<MenuItem> menuItems = menuItemRepository.findAllByOrderByNameAsc();
        return menuItems.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all available menu items
     * 
     * @return List of available menu items
     */
    public List<MenuItemDTO.Response> getAvailableMenuItems() {
        log.info("Fetching available menu items");
        List<MenuItem> menuItems = menuItemRepository.findByIsAvailableTrueOrderByCategoryAscNameAsc();
        return menuItems.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get menu item by ID
     * 
     * @param id Menu item ID
     * @return Menu item response DTO
     * @throws RuntimeException if menu item not found
     */
    public MenuItemDTO.Response getMenuItemById(String id) {
        log.info("Fetching menu item with ID: {}", id);
        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Menu item not found with ID: {}", id);
                    return new RuntimeException("Menu item not found with ID: " + id);
                });
        return convertToResponse(menuItem);
    }

    /**
     * Create a new menu item
     * 
     * @param request Menu item request DTO
     * @return Created menu item response DTO
     * @throws RuntimeException if menu item with same name already exists
     */
    @Transactional
    public MenuItemDTO.Response createMenuItem(MenuItemDTO.Request request) {
        log.info("Creating new menu item: {}", request.getName());

        // Check if menu item with same name already exists
        if (menuItemRepository.existsByNameIgnoreCase(request.getName())) {
            log.error("Menu item already exists with name: {}", request.getName());
            throw new RuntimeException("Menu item already exists with name: " + request.getName());
        }

        MenuItem menuItem = modelMapper.map(request, MenuItem.class);
        MenuItem savedMenuItem = menuItemRepository.save(menuItem);

        log.info("Menu item created successfully with ID: {}", savedMenuItem.getId());
        return convertToResponse(savedMenuItem);
    }

    /**
     * Update an existing menu item
     * 
     * @param id      Menu item ID
     * @param request Menu item request DTO with updated data
     * @return Updated menu item response DTO
     * @throws RuntimeException if menu item not found
     */
    @Transactional
    public MenuItemDTO.Response updateMenuItem(String id, MenuItemDTO.Request request) {
        log.info("Updating menu item with ID: {}", id);

        MenuItem existingMenuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Menu item not found with ID: {}", id);
                    return new RuntimeException("Menu item not found with ID: " + id);
                });

        // Check if another menu item exists with the same name
        menuItemRepository.findByNameIgnoreCase(request.getName())
                .ifPresent(item -> {
                    if (!item.getId().equals(id)) {
                        log.error("Another menu item exists with name: {}", request.getName());
                        throw new RuntimeException("Another menu item exists with name: " + request.getName());
                    }
                });

        // Update fields
        existingMenuItem.setName(request.getName());
        existingMenuItem.setCategory(request.getCategory());
        existingMenuItem.setPrice(request.getPrice());
        existingMenuItem.setDescription(request.getDescription());
        existingMenuItem.setImageUrl(request.getImageUrl());
        existingMenuItem.setIsAvailable(request.getIsAvailable());
        existingMenuItem.setPortionSize(request.getPortionSize());

        MenuItem updatedMenuItem = menuItemRepository.save(existingMenuItem);

        log.info("Menu item updated successfully: {}", updatedMenuItem.getId());
        return convertToResponse(updatedMenuItem);
    }

    /**
     * Delete a menu item
     * 
     * @param id Menu item ID
     * @throws RuntimeException if menu item not found
     */
    @Transactional
    public void deleteMenuItem(String id) {
        log.info("Deleting menu item with ID: {}", id);

        if (!menuItemRepository.existsById(id)) {
            log.error("Menu item not found with ID: {}", id);
            throw new RuntimeException("Menu item not found with ID: " + id);
        }

        menuItemRepository.deleteById(id);
        log.info("Menu item deleted successfully: {}", id);
    }

    /**
     * Toggle menu item availability
     * 
     * @param id Menu item ID
     * @return Updated menu item response DTO
     * @throws RuntimeException if menu item not found
     */
    @Transactional
    public MenuItemDTO.Response toggleAvailability(String id) {
        log.info("Toggling availability for menu item: {}", id);

        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Menu item not found with ID: {}", id);
                    return new RuntimeException("Menu item not found with ID: " + id);
                });

        menuItem.toggleAvailability();
        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);

        log.info("Menu item availability toggled: {} - Available: {}", id, updatedMenuItem.getIsAvailable());
        return convertToResponse(updatedMenuItem);
    }

    /**
     * Update menu item availability
     * 
     * @param id          Menu item ID
     * @param isAvailable New availability status
     * @return Updated menu item response DTO
     */
    @Transactional
    public MenuItemDTO.Response updateAvailability(String id, Boolean isAvailable) {
        log.info("Updating availability for menu item {}: {}", id, isAvailable);

        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Menu item not found with ID: {}", id);
                    return new RuntimeException("Menu item not found with ID: " + id);
                });

        menuItem.setIsAvailable(isAvailable);
        MenuItem updatedMenuItem = menuItemRepository.save(menuItem);

        log.info("Menu item availability updated: {}", id);
        return convertToResponse(updatedMenuItem);
    }

    /**
     * Get menu items by category
     * 
     * @param category Menu category
     * @return List of menu items in the specified category
     */
    public List<MenuItemDTO.Response> getMenuItemsByCategory(MenuCategory category) {
        log.info("Fetching menu items by category: {}", category);
        List<MenuItem> menuItems = menuItemRepository.findByCategory(category);
        return menuItems.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Search menu items by name
     * 
     * @param name Search term (partial name)
     * @return List of menu items matching the search term
     */
    public List<MenuItemDTO.Response> searchMenuItems(String name) {
        log.info("Searching menu items by name: {}", name);
        List<MenuItem> menuItems = menuItemRepository.searchByName(name);
        return menuItems.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Search available menu items by name
     * 
     * @param name Search term
     * @return List of available menu items matching the search term
     */
    public List<MenuItemDTO.Response> searchAvailableMenuItems(String name) {
        log.info("Searching available menu items by name: {}", name);
        List<MenuItem> menuItems = menuItemRepository.searchAvailableByName(name);
        return menuItems.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get menu items filtered by category and availability
     * 
     * @param category    Optional category filter
     * @param isAvailable Optional availability filter
     * @return List of filtered menu items
     */
    public List<MenuItemDTO.Response> getFilteredMenuItems(MenuCategory category, Boolean isAvailable) {
        log.info("Fetching menu items with filters - Category: {}, Available: {}", category, isAvailable);

        List<MenuItem> menuItems;

        if (category != null && isAvailable != null) {
            menuItems = menuItemRepository.findByCategoryAndIsAvailable(category, isAvailable);
        } else if (category != null) {
            menuItems = menuItemRepository.findByCategory(category);
        } else if (isAvailable != null) {
            menuItems = menuItemRepository.findByIsAvailable(isAvailable);
        } else {
            menuItems = menuItemRepository.findAllByOrderByNameAsc();
        }

        return menuItems.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get price history for a menu item
     * 
     * @param id Menu item ID
     * @return List of price history entries
     * @throws RuntimeException if menu item not found
     */
    public List<com.restaurant.model.PriceHistory> getPriceHistory(String id) {
        log.info("Fetching price history for menu item: {}", id);

        MenuItem menuItem = menuItemRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Menu item not found with ID: {}", id);
                    return new RuntimeException("Menu item not found with ID: " + id);
                });

        return menuItem.getPriceHistory() != null ? menuItem.getPriceHistory() : new java.util.ArrayList<>();
    }

    /**
     * Get menu statistics
     * 
     * @return Map containing various statistics
     */
    public MenuStatistics getMenuStatistics() {
        log.info("Fetching menu statistics");

        long totalItems = menuItemRepository.count();
        long availableItems = menuItemRepository.countByIsAvailableTrue();
        long starters = menuItemRepository.countByCategory(MenuCategory.STARTERS);
        long mainCourse = menuItemRepository.countByCategory(MenuCategory.MAIN_COURSE);
        long beverages = menuItemRepository.countByCategory(MenuCategory.BEVERAGES);
        long desserts = menuItemRepository.countByCategory(MenuCategory.DESSERTS);

        return new MenuStatistics(totalItems, availableItems, starters, mainCourse, beverages, desserts);
    }

    /**
     * Convert MenuItem entity to Response DTO
     * 
     * @param menuItem MenuItem entity
     * @return MenuItemDTO.Response
     */
    private MenuItemDTO.Response convertToResponse(MenuItem menuItem) {
        return new MenuItemDTO.Response(
                menuItem.getId(),
                menuItem.getName(),
                menuItem.getCategory(),
                menuItem.getPrice(),
                menuItem.getDescription(),
                menuItem.getImageUrl(),
                menuItem.getIsAvailable(),
                menuItem.getPortionSize(),
                menuItem.getCreatedAt(),
                menuItem.getUpdatedAt());
    }

    /**
     * Menu Statistics DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class MenuStatistics {
        private long totalItems;
        private long availableItems;
        private long starters;
        private long mainCourse;
        private long beverages;
        private long desserts;
    }
}
