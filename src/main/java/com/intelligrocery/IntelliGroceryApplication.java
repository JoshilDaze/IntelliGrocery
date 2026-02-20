package com.intelligrocery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * IntelliGrocery – Main Application Entry Point
 * <p>
 * Bootstraps the Spring context with caching and transaction management enabled.
 */
@SpringBootApplication
@EnableCaching
@EnableTransactionManagement
public class IntelliGroceryApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntelliGroceryApplication.class, args);
    }
}
