package com.restaurant.service;

import com.restaurant.model.ComboMeal;
import com.restaurant.model.MenuItem;
import com.restaurant.repository.ComboMealRepository;
import com.restaurant.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ComboMeal Service
 * 
 * Business logic layer for combo meal management.
 * Handles CRUD operations, validation, and combo availability management.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ComboMealService {

    private final ComboMealRepository comboMealRepository;
    private final MenuItemRepository menuItemRepository;

    /**
     * Get all combo meals
     * 
     * @return List of all combos
     */
    public List<ComboMeal> getAllComboMeals() {
        log.info("Fetching all combo meals");
        return comboMealRepository.findAllByOrderByNameAsc();
    }

    /**
     * Get available combo meals
     * 
     * @return List of available combos
     */
    public List<ComboMeal> getAvailableComboMeals() {
        log.info("Fetching available combo meals");
        return comboMealRepository.findAvailableValidCombos(true, LocalDateTime.now());
    }

    /**
     * Get combo meal by ID
     * 
     * @param id Combo meal ID
     * @return Combo meal
     * @throws RuntimeException if not found
     */
    public ComboMeal getComboMealById(String id) {
        log.info("Fetching combo meal with ID: {}", id);
        return comboMealRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Combo meal not found with ID: {}", id);
                    return new RuntimeException("Combo meal not found with ID: " + id);
                });
    }

    /**
     * Create new combo meal
     * 
     * @param comboMeal Combo meal to create
     * @return Created combo meal
     * @throws RuntimeException if validation fails
     */
    @Transactional
    public ComboMeal createComboMeal(ComboMeal comboMeal) {
        log.info("Creating new combo meal: {}", comboMeal.getName());

        // Check for duplicate name
        if (comboMealRepository.existsByNameIgnoreCase(comboMeal.getName())) {
            log.error("Combo meal already exists with name: {}", comboMeal.getName());
            throw new RuntimeException("Combo meal already exists with name: " + comboMeal.getName());
        }

        // Validate menuItems exist
        validateMenuItems(comboMeal.getMenuItems());

        ComboMeal savedCombo = comboMealRepository.save(comboMeal);
        log.info("Combo meal created successfully with ID: {}", savedCombo.getId());
        return savedCombo;
    }

    /**
     * Update combo meal
     * 
     * @param id        Combo meal ID
     * @param comboMeal Updated combo meal data
     * @return Updated combo meal
     * @throws RuntimeException if not found or validation fails
     */
    @Transactional
    public ComboMeal updateComboMeal(String id, ComboMeal comboMeal) {
        log.info("Updating combo meal with ID: {}", id);

        ComboMeal existingCombo = comboMealRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Combo meal not found with ID: {}", id);
                    return new RuntimeException("Combo meal not found with ID: " + id);
                });

        // Check for duplicate name
        comboMealRepository.findByNameIgnoreCase(comboMeal.getName())
                .ifPresent(combo -> {
                    if (!combo.getId().equals(id)) {
                        log.error("Another combo meal exists with name: {}", comboMeal.getName());
                        throw new RuntimeException("Another combo meal exists with name: " + comboMeal.getName());
                    }
                });

        // Validate menu items
        validateMenuItems(comboMeal.getMenuItems());

        // Update fields
        existingCombo.setName(comboMeal.getName());
        existingCombo.setDescription(comboMeal.getDescription());
        existingCombo.setMenuItems(comboMeal.getMenuItems());
        existingCombo.setComboPrice(comboMeal.getComboPrice());
        existingCombo.setImageUrl(comboMeal.getImageUrl());
        existingCombo.setIsAvailable(comboMeal.getIsAvailable());
        existingCombo.setComboCategory(comboMeal.getComboCategory());
        existingCombo.setValidFrom(comboMeal.getValidFrom());
        existingCombo.setValidUntil(comboMeal.getValidUntil());

        ComboMeal updatedCombo = comboMealRepository.save(existingCombo);
        log.info("Combo meal updated successfully: {}", updatedCombo.getId());
        return updatedCombo;
    }

    /**
     * Delete combo meal
     * 
     * @param id Combo meal ID
     * @throws RuntimeException if not found
     */
    @Transactional
    public void deleteComboMeal(String id) {
        log.info("Deleting combo meal with ID: {}", id);

        if (!comboMealRepository.existsById(id)) {
            log.error("Combo meal not found with ID: {}", id);
            throw new RuntimeException("Combo meal not found with ID: " + id);
        }

        comboMealRepository.deleteById(id);
        log.info("Combo meal deleted successfully: {}", id);
    }

    /**
     * Toggle combo availability
     * 
     * @param id Combo meal ID
     * @return Updated combo meal
     * @throws RuntimeException if not found
     */
    @Transactional
    public ComboMeal toggleAvailability(String id) {
        log.info("Toggling availability for combo meal: {}", id);

        ComboMeal comboMeal = comboMealRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Combo meal not found with ID: {}", id);
                    return new RuntimeException("Combo meal not found with ID: " + id);
                });

        comboMeal.toggleAvailability();
        ComboMeal updatedCombo = comboMealRepository.save(comboMeal);

        log.info("Combo meal availability toggled: {} - Available: {}", id, updatedCombo.getIsAvailable());
        return updatedCombo;
    }

    /**
     * Search combo meals by name
     * 
     * @param name Search term
     * @return List of matching combos
     */
    public List<ComboMeal> searchComboMeals(String name) {
        log.info("Searching combo meals by name: {}", name);
        return comboMealRepository.searchByName(name);
    }

    /**
     * Get combos by category
     * 
     * @param category Combo category
     * @return List of combos in category
     */
    public List<ComboMeal> getCombosByCategory(String category) {
        log.info("Fetching combos by category: {}", category);
        return comboMealRepository.findByComboCategory(category);
    }

    /**
     * Get currently valid combos
     * 
     * @return List of valid combos
     */
    public List<ComboMeal> getValidCombos() {
        log.info("Fetching currently valid combos");
        return comboMealRepository.findValidCombos(LocalDateTime.now());
    }

    /**
     * Get combos containing a specific menu item
     * 
     * @param menuItemId Menu item ID
     * @return List of combos containing the item
     */
    public List<ComboMeal> getCombosByMenuItem(String menuItemId) {
        log.info("Fetching combos containing menu item: {}", menuItemId);
        return comboMealRepository.findByMenuItemId(menuItemId);
    }

    /**
     * Get combos expiring soon (within next 7 days)
     * 
     * @return List of expiring combos
     */
    public List<ComboMeal> getExpiringSoon() {
        log.info("Fetching combos expiring soon");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sevenDaysLater = now.plusDays(7);
        return comboMealRepository.findExpiringSoon(now, sevenDaysLater);
    }

    /**
     * Get combo statistics
     * 
     * @return Combo statistics
     */
    public ComboStatistics getComboStatistics() {
        log.info("Fetching combo statistics");

        long totalCombos = comboMealRepository.count();
        long availableCombos = comboMealRepository.countByIsAvailableTrue();
        long validCombos = comboMealRepository.findValidCombos(LocalDateTime.now()).size();

        return new ComboStatistics(totalCombos, availableCombos, validCombos);
    }

    /**
     * Validate that all menu items exist
     * 
     * @param menuItems List of menu items to validate
     * @throws RuntimeException if any item not found
     */
    private void validateMenuItems(List<MenuItem> menuItems) {
        if (menuItems == null || menuItems.isEmpty()) {
            throw new RuntimeException("Combo must contain at least one menu item");
        }

        for (MenuItem item : menuItems) {
            if (item.getId() == null || !menuItemRepository.existsById(item.getId())) {
                throw new RuntimeException("Menu item not found with ID: " + item.getId());
            }
        }
    }

    /**
     * Combo Statistics DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class ComboStatistics {
        private long totalCombos;
        private long availableCombos;
        private long validCombos;
    }
}
