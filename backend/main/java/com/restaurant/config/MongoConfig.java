package com.restaurant.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * MongoDB Configuration
 * 
 * Configures MongoDB repositories and database connection settings.
 * Additional configuration is in application.properties
 */
@Configuration
@EnableMongoRepositories(basePackages = "com.restaurant.repository")
public class MongoConfig {
    // MongoDB configuration is primarily in application.properties
    // This class can be extended for custom MongoDB configurations like:
    // - Custom converters
    // - MongoDB template customization
    // - Auditing configuration
}
