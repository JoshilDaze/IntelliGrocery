package com.intelligrocery.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * In-memory cache configuration using Caffeine.
 * <p>
 * Each cache has tuned TTL and max-size settings appropriate for grocery data:
 * - products   : 10 min TTL  (updated infrequently, high read volume)
 * - categories : 30 min TTL  (very stable master data)
 * - inventory  : 2  min TTL  (changes frequently with orders)
 * - customers  : 15 min TTL  (moderate change rate)
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();
        manager.registerCustomCache("products",   buildCache(500,  10, TimeUnit.MINUTES));
        manager.registerCustomCache("categories", buildCache(100,  30, TimeUnit.MINUTES));
        manager.registerCustomCache("inventory",  buildCache(500,   2, TimeUnit.MINUTES));
        manager.registerCustomCache("customers",  buildCache(1000, 15, TimeUnit.MINUTES));
        return manager;
    }

    private com.github.benmanes.caffeine.cache.Cache<Object, Object> buildCache(
            int maxSize, long duration, TimeUnit unit) {

        return Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(duration, unit)
                .recordStats()   // exposes hit/miss metrics to Actuator
                .build();
    }
}
