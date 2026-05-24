package com.restaurant.config;

import com.restaurant.model.*;
import com.restaurant.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Data Loader Configuration
 * 
 * Loads sample data into MongoDB Atlas on application startup
 * Only runs if collections are empty
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@Configuration
@RequiredArgsConstructor
public class DataLoader {

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            MenuItemRepository menuItemRepository,
            IngredientRepository ingredientRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {
            System.out.println("\n========================================");
            System.out.println("🔄 Checking for sample data...");
            System.out.println("========================================\n");

            // Clear existing data and reload (for updates)
            boolean shouldReload = false; // Set to true to force reload

            if (shouldReload) {
                System.out.println("🗑️  Clearing existing data for fresh reload...");
                userRepository.deleteAll();
                menuItemRepository.deleteAll();
                ingredientRepository.deleteAll();
                System.out.println("✅ Existing data cleared\n");
            }

            // Load Users if empty
            if (userRepository.count() == 0) {
                loadUsers(userRepository, passwordEncoder);
            } else {
                System.out.println("✅ Users already exist (" + userRepository.count() + " users). Skipping user data load.");
                System.out.println("   💡 To reload data, set shouldReload = true in DataLoader.java\n");
            }

            // Load Menu Items if empty
            if (menuItemRepository.count() == 0) {
                loadMenuItems(menuItemRepository);
            } else {
                System.out.println("✅ Menu items already exist (" + menuItemRepository.count() + " items). Skipping menu data load.");
                System.out.println("   💡 To reload data, set shouldReload = true in DataLoader.java\n");
            }

            // Load Ingredients if empty
            if (ingredientRepository.count() == 0) {
                loadIngredients(ingredientRepository);
            } else {
                System.out.println("✅ Ingredients already exist (" + ingredientRepository.count() + " items). Skipping ingredient data load.");
                System.out.println("   💡 To reload data, set shouldReload = true in DataLoader.java\n");
            }

            System.out.println("\n========================================");
            System.out.println("✅ Sample data initialization complete!");
            System.out.println("========================================\n");
        };
    }

    /**
     * Load sample users
     */
    private void loadUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        System.out.println("📝 Loading sample users...");

        List<User> users = Arrays.asList(
                new User("admin", "admin@restaurant.com",
                        passwordEncoder.encode("admin123"),
                        "Admin User", "ADMIN", true),

                new User("chef1", "chef@restaurant.com",
                        passwordEncoder.encode("chef123"),
                        "Head Chef", "CHEF", true),

                new User("waiter1", "waiter@restaurant.com",
                        passwordEncoder.encode("waiter123"),
                        "Senior Waiter", "WAITER", true),

                new User("john_doe", "john@restaurant.com",
                        passwordEncoder.encode("user123"),
                        "John Doe", "USER", true)
        );

        userRepository.saveAll(users);
        System.out.println("✅ Loaded " + users.size() + " users");
        System.out.println("   - Admin: admin / admin123");
        System.out.println("   - Chef: chef1 / chef123");
        System.out.println("   - Waiter: waiter1 / waiter123");
        System.out.println("   - User: john_doe / user123\n");
    }

    /**
     * Load sample menu items (Sri Lankan Restaurant - Prices in LKR)
     */
    private void loadMenuItems(MenuItemRepository menuItemRepository) {
        System.out.println("📝 Loading sample menu items...");

        List<MenuItem> menuItems = Arrays.asList(
                // STARTERS
                createMenuItem("Spring Rolls", MenuCategory.STARTERS, "850.00",
                        "Crispy vegetable spring rolls served with sweet chili sauce", "4 pieces"),

                createMenuItem("Chicken Wings", MenuCategory.STARTERS, "1250.00",
                        "Spicy buffalo chicken wings with blue cheese dip", "8 pieces"),

                createMenuItem("Garlic Bread", MenuCategory.STARTERS, "650.00",
                        "Toasted bread with garlic butter and herbs", "6 slices"),

                createMenuItem("Devilled Chicken", MenuCategory.STARTERS, "950.00",
                        "Spicy Sri Lankan style devilled chicken", "250g"),

                createMenuItem("Fish Cutlets", MenuCategory.STARTERS, "750.00",
                        "Deep fried fish cutlets with chili sauce", "5 pieces"),

                // MAIN COURSE
                createMenuItem("Chicken Fried Rice", MenuCategory.MAIN_COURSE, "1450.00",
                        "Sri Lankan style fried rice with chicken and vegetables", "1 plate"),

                createMenuItem("Kottu Roti", MenuCategory.MAIN_COURSE, "1350.00",
                        "Chopped roti with vegetables, egg and chicken", "1 plate"),

                createMenuItem("Rice and Curry", MenuCategory.MAIN_COURSE, "1200.00",
                        "Traditional Sri Lankan rice with chicken curry and sides", "1 plate"),

                createMenuItem("Nasi Goreng", MenuCategory.MAIN_COURSE, "1550.00",
                        "Indonesian style fried rice with chicken and egg", "1 plate"),

                createMenuItem("Grilled Chicken", MenuCategory.MAIN_COURSE, "1850.00",
                        "Grilled chicken breast with vegetables and mashed potatoes", "350g"),

                createMenuItem("Beef Burger", MenuCategory.MAIN_COURSE, "1650.00",
                        "Juicy beef patty with cheese, lettuce, tomato, and fries", "1 burger"),

                createMenuItem("Pasta Carbonara", MenuCategory.MAIN_COURSE, "1750.00",
                        "Creamy pasta with bacon, parmesan, and black pepper", "1 plate"),

                createMenuItem("Fish and Chips", MenuCategory.MAIN_COURSE, "1950.00",
                        "Battered fish fillet with crispy fries and tartar sauce", "1 plate"),

                createMenuItem("Vegetable Fried Rice", MenuCategory.MAIN_COURSE, "1100.00",
                        "Mixed vegetables fried rice", "1 plate"),

                createMenuItem("Seafood Fried Rice", MenuCategory.MAIN_COURSE, "2150.00",
                        "Fried rice with prawns, squid and fish", "1 plate"),

                // BEVERAGES
                createMenuItem("Coca Cola", MenuCategory.BEVERAGES, "250.00",
                        "Chilled Coca Cola", "330ml"),

                createMenuItem("Fresh Lime Juice", MenuCategory.BEVERAGES, "350.00",
                        "Freshly squeezed lime juice", "250ml"),

                createMenuItem("Fresh Orange Juice", MenuCategory.BEVERAGES, "450.00",
                        "Freshly squeezed orange juice", "250ml"),

                createMenuItem("Iced Coffee", MenuCategory.BEVERAGES, "550.00",
                        "Cold brew coffee with ice and milk", "350ml"),

                createMenuItem("Iced Milo", MenuCategory.BEVERAGES, "450.00",
                        "Chilled Milo drink", "350ml"),

                createMenuItem("King Coconut", MenuCategory.BEVERAGES, "300.00",
                        "Fresh king coconut water", "1 coconut"),

                createMenuItem("Mineral Water", MenuCategory.BEVERAGES, "150.00",
                        "Still mineral water", "500ml"),

                createMenuItem("Faluda", MenuCategory.BEVERAGES, "650.00",
                        "Traditional Sri Lankan sweet drink with ice cream", "1 glass"),

                // DESSERTS
                createMenuItem("Watalappan", MenuCategory.DESSERTS, "450.00",
                        "Traditional Sri Lankan coconut custard pudding", "1 portion"),

                createMenuItem("Chocolate Cake", MenuCategory.DESSERTS, "750.00",
                        "Rich chocolate cake with vanilla ice cream", "1 slice"),

                createMenuItem("Tiramisu", MenuCategory.DESSERTS, "850.00",
                        "Classic Italian dessert with coffee and mascarpone", "1 portion"),

                createMenuItem("Ice Cream Sundae", MenuCategory.DESSERTS, "650.00",
                        "Three scoops of ice cream with toppings", "1 bowl"),

                createMenuItem("Curd with Treacle", MenuCategory.DESSERTS, "400.00",
                        "Traditional buffalo curd with kithul treacle", "1 bowl")
        );

        menuItemRepository.saveAll(menuItems);
        System.out.println("✅ Loaded " + menuItems.size() + " menu items (Prices in LKR)");
        System.out.println("   - Starters: 5 items");
        System.out.println("   - Main Course: 10 items");
        System.out.println("   - Beverages: 8 items");
        System.out.println("   - Desserts: 5 items\n");
    }

    /**
     * Load sample ingredients (Prices in LKR)
     */
    private void loadIngredients(IngredientRepository ingredientRepository) {
        System.out.println("📝 Loading sample ingredients...");

        List<Ingredient> ingredients = Arrays.asList(
                // Vegetables
                createIngredient("Tomatoes", 50.0, Unit.KG, 10.0, "Vegetables",
                        "Fresh Farm Suppliers", 180.0, LocalDate.now().plusDays(7)),

                createIngredient("Onions", 30.0, Unit.KG, 8.0, "Vegetables",
                        "Fresh Farm Suppliers", 120.0, LocalDate.now().plusDays(14)),

                createIngredient("Lettuce", 15.0, Unit.KG, 5.0, "Vegetables",
                        "Fresh Farm Suppliers", 250.0, LocalDate.now().plusDays(5)),

                createIngredient("Potatoes", 100.0, Unit.KG, 20.0, "Vegetables",
                        "Fresh Farm Suppliers", 90.0, LocalDate.now().plusDays(30)),

                createIngredient("Carrots", 40.0, Unit.KG, 10.0, "Vegetables",
                        "Fresh Farm Suppliers", 150.0, LocalDate.now().plusDays(10)),

                createIngredient("Cabbage", 35.0, Unit.KG, 8.0, "Vegetables",
                        "Fresh Farm Suppliers", 100.0, LocalDate.now().plusDays(7)),

                // Meat & Poultry
                createIngredient("Chicken Breast", 40.0, Unit.KG, 10.0, "Meat",
                        "Quality Meats Ltd", 850.0, LocalDate.now().plusDays(3)),

                createIngredient("Beef Mince", 25.0, Unit.KG, 8.0, "Meat",
                        "Quality Meats Ltd", 1200.0, LocalDate.now().plusDays(2)),

                createIngredient("Bacon", 15.0, Unit.KG, 5.0, "Meat",
                        "Quality Meats Ltd", 1500.0, LocalDate.now().plusDays(10)),

                createIngredient("Chicken Legs", 30.0, Unit.KG, 8.0, "Meat",
                        "Quality Meats Ltd", 650.0, LocalDate.now().plusDays(3)),

                // Seafood
                createIngredient("Prawns", 20.0, Unit.KG, 5.0, "Seafood",
                        "Ocean Fresh Suppliers", 2500.0, LocalDate.now().plusDays(2)),

                createIngredient("Fish Fillets", 25.0, Unit.KG, 8.0, "Seafood",
                        "Ocean Fresh Suppliers", 1800.0, LocalDate.now().plusDays(2)),

                createIngredient("Squid", 15.0, Unit.KG, 5.0, "Seafood",
                        "Ocean Fresh Suppliers", 1600.0, LocalDate.now().plusDays(2)),

                // Dairy
                createIngredient("Milk", 60.0, Unit.L, 15.0, "Dairy",
                        "Dairy Fresh Co", 180.0, LocalDate.now().plusDays(5)),

                createIngredient("Cheese", 20.0, Unit.KG, 5.0, "Dairy",
                        "Dairy Fresh Co", 1800.0, LocalDate.now().plusDays(20)),

                createIngredient("Butter", 10.0, Unit.KG, 3.0, "Dairy",
                        "Dairy Fresh Co", 1200.0, LocalDate.now().plusDays(30)),

                createIngredient("Curd", 25.0, Unit.KG, 8.0, "Dairy",
                        "Dairy Fresh Co", 350.0, LocalDate.now().plusDays(7)),

                // Pantry
                createIngredient("Rice", 80.0, Unit.KG, 20.0, "Pantry",
                        "Wholesale Foods", 150.0, null),

                createIngredient("Pasta", 40.0, Unit.KG, 10.0, "Pantry",
                        "Wholesale Foods", 450.0, null),

                createIngredient("Flour", 50.0, Unit.KG, 15.0, "Pantry",
                        "Wholesale Foods", 120.0, null),

                createIngredient("Sugar", 30.0, Unit.KG, 10.0, "Pantry",
                        "Wholesale Foods", 180.0, null),

                createIngredient("Salt", 20.0, Unit.KG, 5.0, "Pantry",
                        "Wholesale Foods", 50.0, null),

                createIngredient("Coconut Oil", 25.0, Unit.L, 8.0, "Pantry",
                        "Wholesale Foods", 650.0, null),

                createIngredient("Soy Sauce", 15.0, Unit.L, 5.0, "Pantry",
                        "Wholesale Foods", 850.0, null),

                // Spices
                createIngredient("Curry Powder", 10.0, Unit.KG, 3.0, "Spices",
                        "Spice Traders", 1200.0, null),

                createIngredient("Chili Powder", 8.0, Unit.KG, 2.0, "Spices",
                        "Spice Traders", 1500.0, null),

                createIngredient("Turmeric", 5.0, Unit.KG, 2.0, "Spices",
                        "Spice Traders", 1800.0, null),

                // Beverages
                createIngredient("Coca Cola", 100.0, Unit.PIECES, 20.0, "Beverages",
                        "Beverage Distributors", 120.0, LocalDate.now().plusDays(180)),

                createIngredient("Orange Juice", 40.0, Unit.L, 10.0, "Beverages",
                        "Beverage Distributors", 450.0, LocalDate.now().plusDays(7)),

                createIngredient("Coffee Beans", 15.0, Unit.KG, 5.0, "Beverages",
                        "Coffee Roasters", 3500.0, LocalDate.now().plusDays(90)),

                createIngredient("Milo Powder", 20.0, Unit.KG, 5.0, "Beverages",
                        "Beverage Distributors", 1200.0, LocalDate.now().plusDays(180))
        );

        ingredientRepository.saveAll(ingredients);
        System.out.println("✅ Loaded " + ingredients.size() + " ingredients (Prices in LKR)");
        System.out.println("   - Vegetables: 6 items");
        System.out.println("   - Meat & Poultry: 4 items");
        System.out.println("   - Seafood: 3 items");
        System.out.println("   - Dairy: 4 items");
        System.out.println("   - Pantry: 7 items");
        System.out.println("   - Spices: 3 items");
        System.out.println("   - Beverages: 4 items\n");
    }

    /**
     * Helper method to create menu item
     */
    private MenuItem createMenuItem(String name, MenuCategory category,
            String price, String description, String portionSize) {
        MenuItem item = new MenuItem();
        item.setName(name);
        item.setCategory(category);
        item.setPrice(new BigDecimal(price));
        item.setDescription(description);
        item.setPortionSize(portionSize);
        item.setIsAvailable(true);
        return item;
    }

    /**
     * Helper method to create ingredient
     */
    private Ingredient createIngredient(String name, Double quantity, Unit unit,
            Double minimumLevel, String category, String supplier,
            Double costPerUnit, LocalDate expiryDate) {
        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);
        ingredient.setQuantity(quantity);
        ingredient.setUnit(unit);
        ingredient.setMinimumLevel(minimumLevel);
        ingredient.setCategory(category);
        ingredient.setSupplier(supplier);
        ingredient.setCostPerUnit(costPerUnit);
        ingredient.setExpiryDate(expiryDate);
        return ingredient;
    }
}
