package com.restaurant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.modelmapper.ModelMapper;

/**
 * Main Application class for Restaurant Management System
 * 
 * This application provides comprehensive restaurant operations management
 * including food item management, order processing, and role-based access
 * control.
 * 
 * Roles: ADMIN, CHEF, WAITER
 * 
 * @author Restaurant Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableMongoAuditing
public class RestaurantManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(RestaurantManagementApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("🍽️  Restaurant Management System Started");
        System.out.println("========================================");
        System.out.println("Server running on: http://localhost:8080/api");
        System.out.println("MongoDB Database: restaurant_db");
        System.out.println("========================================\n");
    }

    /**
     * ModelMapper bean for DTO to Entity mapping
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        // Configure strict matching strategy
        modelMapper.getConfiguration()
                .setSkipNullEnabled(true)
                .setAmbiguityIgnored(true);
        return modelMapper;
    }
}
