package com.restaurant.service;

import com.restaurant.model.Ingredient;
import com.restaurant.model.StockAdjustment;
import com.restaurant.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Inventory Service
 * 
 * Business logic for inventory management.
 * Handles CRUD operations, stock adjustments, and alerts.
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final IngredientRepository ingredientRepository;

    /**
     * Get all ingredients
     * 
     * @return List of all ingredients sorted by name
     */
    public List<Ingredient> getAllIngredients() {
        log.info("Fetching all ingredients");
        return ingredientRepository.findAllByOrderByNameAsc();
    }

    /**
     * Get ingredient by ID
     * 
     * @param id Ingredient ID
     * @return Ingredient
     * @throws RuntimeException if not found
     */
    public Ingredient getIngredientById(String id) {
        log.info("Fetching ingredient with ID: {}", id);
        return ingredientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Ingredient not found with ID: {}", id);
                    return new RuntimeException("Ingredient not found with ID: " + id);
                });
    }

    /**
     * Create new ingredient
     * 
     * @param ingredient Ingredient to create
     * @return Created ingredient
     * @throws RuntimeException if name already exists
     */
    @Transactional
    public Ingredient createIngredient(Ingredient ingredient) {
        log.info("Creating new ingredient: {}", ingredient.getName());

        // Check for duplicate name
        if (ingredientRepository.existsByNameIgnoreCase(ingredient.getName())) {
            log.error("Ingredient already exists with name: {}", ingredient.getName());
            throw new RuntimeException("Ingredient already exists with name: " + ingredient.getName());
        }

        Ingredient saved = ingredientRepository.save(ingredient);
        log.info("Ingredient created successfully with ID: {}", saved.getId());

        // Check if low stock immediately
        if (saved.isLowStock()) {
            log.warn("ALERT: New ingredient {} is already below minimum level", saved.getName());
        }

        return saved;
    }

    /**
     * Update ingredient
     * 
     * @param id         Ingredient ID
     * @param ingredient Updated data
     * @return Updated ingredient
     * @throws RuntimeException if not found or duplicate name
     */
    @Transactional
    public Ingredient updateIngredient(String id, Ingredient ingredient) {
        log.info("Updating ingredient with ID: {}", id);

        Ingredient existing = ingredientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Ingredient not found with ID: {}", id);
                    return new RuntimeException("Ingredient not found with ID: " + id);
                });

        // Check for duplicate name (excluding current ingredient)
        ingredientRepository.findByNameIgnoreCase(ingredient.getName())
                .ifPresent(ing -> {
                    if (!ing.getId().equals(id)) {
                        log.error("Another ingredient exists with name: {}", ingredient.getName());
                        throw new RuntimeException("Another ingredient exists with name: " + ingredient.getName());
                    }
                });

        // Update fields
        existing.setName(ingredient.getName());
        existing.setQuantity(ingredient.getQuantity());
        existing.setUnit(ingredient.getUnit());
        existing.setMinimumLevel(ingredient.getMinimumLevel());
        existing.setExpiryDate(ingredient.getExpiryDate());
        existing.setCategory(ingredient.getCategory());
        existing.setSupplier(ingredient.getSupplier());
        existing.setCostPerUnit(ingredient.getCostPerUnit());
        existing.setStorageLocation(ingredient.getStorageLocation());
        existing.setNotes(ingredient.getNotes());

        Ingredient updated = ingredientRepository.save(existing);
        log.info("Ingredient updated successfully: {}", updated.getId());

        // Check alerts after update
        checkAndLogAlerts(updated);

        return updated;
    }

    /**
     * Delete ingredient
     * 
     * @param id Ingredient ID
     * @throws RuntimeException if not found
     */
    @Transactional
    public void deleteIngredient(String id) {
        log.info("Deleting ingredient with ID: {}", id);

        if (!ingredientRepository.existsById(id)) {
            log.error("Ingredient not found with ID: {}", id);
            throw new RuntimeException("Ingredient not found with ID: " + id);
        }

        ingredientRepository.deleteById(id);
        log.info("Ingredient deleted successfully: {}", id);
    }

    /**
     * Adjust stock quantity
     * 
     * @param id         Ingredient ID
     * @param type       Adjustment type (ADDITION, REMOVAL, CORRECTION)
     * @param quantity   Quantity to add/remove
     * @param reason     Reason for adjustment
     * @param adjustedBy User making adjustment
     * @return Updated ingredient
     * @throws RuntimeException if not found
     */
    @Transactional
    public Ingredient adjustStock(String id, StockAdjustment.AdjustmentType type,
            Double quantity, String reason, String adjustedBy) {
        log.info("Adjusting stock for ingredient ID: {} - Type: {}, Quantity: {}",
                id, type, quantity);

        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Ingredient not found with ID: {}", id);
                    return new RuntimeException("Ingredient not found with ID: " + id);
                });

        // Validate quantity
        if (quantity == null || quantity < 0) {
            throw new RuntimeException("Invalid quantity: " + quantity);
        }

        // Adjust stock and record history
        ingredient.adjustStock(type, quantity, reason, adjustedBy);

        Ingredient updated = ingredientRepository.save(ingredient);
        log.info("Stock adjusted successfully for {}: {} -> {}",
                ingredient.getName(),
                ingredient.getQuantity() - quantity,
                ingredient.getQuantity());

        // Check alerts after adjustment
        checkAndLogAlerts(updated);

        return updated;
    }

    /**
     * Get low-stock items
     * Items where quantity < minimumLevel
     * 
     * @return List of low-stock ingredients
     */
    public List<Ingredient> getLowStockItems() {
        log.info("Fetching low-stock items");
        List<Ingredient> lowStockItems = ingredientRepository.findLowStockItems();
        log.info("Found {} low-stock items", lowStockItems.size());
        return lowStockItems;
    }

    /**
     * Get items expiring within specified days
     * 
     * @param days Number of days from now
     * @return List of expiring ingredients
     */
    public List<Ingredient> getExpiringItems(int days) {
        log.info("Fetching items expiring within {} days", days);
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);

        List<Ingredient> expiringItems = ingredientRepository.findExpiringBetween(today, futureDate);
        log.info("Found {} items expiring within {} days", expiringItems.size(), days);

        return expiringItems;
    }

    /**
     * Get expired items
     * 
     * @return List of expired ingredients
     */
    public List<Ingredient> getExpiredItems() {
        log.info("Fetching expired items");
        List<Ingredient> expiredItems = ingredientRepository.findExpiredItems(LocalDate.now());
        log.info("Found {} expired items", expiredItems.size());
        return expiredItems;
    }

    /**
     * Search ingredients by name
     * 
     * @param name Search term
     * @return List of matching ingredients
     */
    public List<Ingredient> searchIngredients(String name) {
        log.info("Searching ingredients by name: {}", name);
        return ingredientRepository.searchByName(name);
    }

    /**
     * Get ingredients by category
     * 
     * @param category Category name
     * @return List of ingredients in category
     */
    public List<Ingredient> getIngredientsByCategory(String category) {
        log.info("Fetching ingredients by category: {}", category);
        return ingredientRepository.findByCategory(category);
    }

    /**
     * Get ingredients by supplier
     * 
     * @param supplier Supplier name
     * @return List of ingredients from supplier
     */
    public List<Ingredient> getIngredientsBySupplier(String supplier) {
        log.info("Fetching ingredients by supplier: {}", supplier);
        return ingredientRepository.findBySupplier(supplier);
    }

    /**
     * Get critical items (low stock AND expiring soon)
     * 
     * @param days Days threshold for expiry
     * @return List of critical ingredients
     */
    public List<Ingredient> getCriticalItems(int days) {
        log.info("Fetching critical items (low stock and expiring within {} days)", days);

        List<Ingredient> lowStock = getLowStockItems();
        List<Ingredient> expiring = getExpiringItems(days);

        // Find items in both lists
        List<Ingredient> critical = lowStock.stream()
                .filter(expiring::contains)
                .collect(Collectors.toList());

        log.info("Found {} critical items", critical.size());
        return critical;
    }

    /**
     * Get inventory statistics
     * 
     * @return Inventory statistics
     */
    public InventoryStatistics getInventoryStatistics() {
        log.info("Fetching inventory statistics");

        long totalItems = ingredientRepository.count();
        long lowStockCount = ingredientRepository.countLowStockItems();
        List<Ingredient> expiring7Days = getExpiringItems(7);
        List<Ingredient> expired = getExpiredItems();

        List<Ingredient> allIngredients = ingredientRepository.findAll();
        double totalValue = allIngredients.stream()
                .mapToDouble(Ingredient::getTotalValue)
                .sum();

        return new InventoryStatistics(
                totalItems,
                lowStockCount,
                expiring7Days.size(),
                expired.size(),
                totalValue);
    }

    /**
     * Get stock adjustment history for an ingredient
     * 
     * @param id Ingredient ID
     * @return List of stock adjustments
     */
    public List<StockAdjustment> getStockHistory(String id) {
        log.info("Fetching stock history for ingredient: {}", id);

        Ingredient ingredient = getIngredientById(id);
        return ingredient.getStockHistory() != null ? ingredient.getStockHistory() : List.of();
    }

    /**
     * Check and log alerts for an ingredient
     * 
     * @param ingredient Ingredient to check
     */
    private void checkAndLogAlerts(Ingredient ingredient) {
        if (ingredient.isLowStock()) {
            log.warn("LOW STOCK ALERT: {} - Current: {}, Minimum: {}",
                    ingredient.getName(),
                    ingredient.getQuantity(),
                    ingredient.getMinimumLevel());
        }

        if (ingredient.isExpired()) {
            log.error("EXPIRED ALERT: {} - Expired on: {}",
                    ingredient.getName(),
                    ingredient.getExpiryDate());
        } else if (ingredient.isExpiringSoon(7)) {
            log.warn("EXPIRING SOON ALERT: {} - Expires on: {} ({} days)",
                    ingredient.getName(),
                    ingredient.getExpiryDate(),
                    ingredient.getDaysUntilExpiry());
        }
    }

    /**
     * Record waste for an ingredient
     * 
     * @param id         Ingredient ID
     * @param type       Waste type
     * @param quantity   Quantity wasted
     * @param reason     Reason for waste
     * @param reportedBy Person reporting
     * @param notes      Additional notes
     * @return Updated ingredient
     */
    @Transactional
    public Ingredient recordWaste(String id, com.restaurant.model.WasteRecord.WasteType type,
            Double quantity, String reason, String reportedBy, String notes) {
        log.info("Recording waste for ingredient ID: {} - Type: {}, Quantity: {}",
                id, type, quantity);

        Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Ingredient not found with ID: {}", id);
                    return new RuntimeException("Ingredient not found with ID: " + id);
                });

        // Validate quantity
        if (quantity == null || quantity <= 0) {
            throw new RuntimeException("Invalid waste quantity: " + quantity);
        }

        if (quantity > ingredient.getQuantity()) {
            throw new RuntimeException(
                    String.format("Waste quantity (%.2f) exceeds current stock (%.2f)",
                            quantity, ingredient.getQuantity()));
        }

        // Record waste and adjust stock
        ingredient.recordWaste(type, quantity, reason, reportedBy, notes);

        Ingredient updated = ingredientRepository.save(ingredient);
        log.info("Waste recorded successfully for {}: {}{} wasted",
                ingredient.getName(), quantity, ingredient.getUnit().getSymbol());

        // Check alerts after waste
        checkAndLogAlerts(updated);

        return updated;
    }

    /**
     * Get monthly stock usage report
     * 
     * @param month Month (1-12)
     * @param year  Year
     * @return Monthly report
     */
    public MonthlyReport getMonthlyReport(int month, int year) {
        log.info("Generating monthly report for {}/{}", month, year);

        if (month < 1 || month > 12) {
            throw new RuntimeException("Invalid month: " + month);
        }

        java.time.LocalDateTime startDate = java.time.LocalDateTime.of(year, month, 1, 0, 0);
        java.time.LocalDateTime endDate = startDate.plusMonths(1).minusSeconds(1);

        List<Ingredient> allIngredients = ingredientRepository.findAll();

        double totalUsage = 0.0;
        double totalWastage = 0.0;
        double totalWastageCost = 0.0;
        double currentStockValue = 0.0;
        int lowStockCount = 0;

        java.util.List<MonthlyReport.IngredientUsage> usageList = new java.util.ArrayList<>();

        for (Ingredient ingredient : allIngredients) {
            // Calculate usage from stock adjustments in the month
            double monthlyUsage = 0.0;
            if (ingredient.getStockHistory() != null) {
                monthlyUsage = ingredient.getStockHistory().stream()
                        .filter(adj -> adj.getAdjustedAt().isAfter(startDate) &&
                                adj.getAdjustedAt().isBefore(endDate))
                        .filter(adj -> adj.getType() == com.restaurant.model.StockAdjustment.AdjustmentType.REMOVAL)
                        .mapToDouble(com.restaurant.model.StockAdjustment::getQuantity)
                        .sum();
            }

            // Calculate wastage in the month
            double monthlyWastage = 0.0;
            double monthlyWastageCost = 0.0;
            if (ingredient.getWasteRecords() != null) {
                monthlyWastage = ingredient.getWasteRecords().stream()
                        .filter(wr -> wr.getWasteDate().isAfter(startDate) &&
                                wr.getWasteDate().isBefore(endDate))
                        .mapToDouble(com.restaurant.model.WasteRecord::getQuantity)
                        .sum();

                monthlyWastageCost = ingredient.getWasteRecords().stream()
                        .filter(wr -> wr.getWasteDate().isAfter(startDate) &&
                                wr.getWasteDate().isBefore(endDate))
                        .mapToDouble(wr -> wr.getCostOfWaste() != null ? wr.getCostOfWaste() : 0.0)
                        .sum();
            }

            totalUsage += monthlyUsage;
            totalWastage += monthlyWastage;
            totalWastageCost += monthlyWastageCost;
            currentStockValue += ingredient.getTotalValue();

            if (ingredient.isLowStock()) {
                lowStockCount++;
            }

            // Add to usage list if there was any activity
            if (monthlyUsage > 0 || monthlyWastage > 0) {
                usageList.add(new MonthlyReport.IngredientUsage(
                        ingredient.getId(),
                        ingredient.getName(),
                        ingredient.getUnit(),
                        monthlyUsage,
                        monthlyWastage,
                        monthlyWastageCost,
                        ingredient.getQuantity(),
                        ingredient.getStockStatus()));
            }
        }

        return new MonthlyReport(
                month,
                year,
                startDate.toLocalDate(),
                endDate.toLocalDate(),
                totalUsage,
                totalWastage,
                totalWastageCost,
                currentStockValue,
                allIngredients.size(),
                lowStockCount,
                usageList);
    }

    /**
     * Inventory Statistics DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class InventoryStatistics {
        private long totalItems;
        private long lowStockItems;
        private long expiringIn7Days;
        private long expiredItems;
        private double totalInventoryValue;
    }

    /**
     * Monthly Report DTO
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class MonthlyReport {
        private int month;
        private int year;
        private java.time.LocalDate startDate;
        private java.time.LocalDate endDate;
        private double totalUsage;
        private double totalWastage;
        private double totalWastageCost;
        private double currentStockValue;
        private int totalIngredients;
        private int lowStockItems;
        private java.util.List<IngredientUsage> ingredientUsages;

        @lombok.Data
        @lombok.AllArgsConstructor
        public static class IngredientUsage {
            private String ingredientId;
            private String ingredientName;
            private com.restaurant.model.Unit unit;
            private double usage;
            private double wastage;
            private double wastageCost;
            private double currentQuantity;
            private String stockStatus;
        }
    }
}
