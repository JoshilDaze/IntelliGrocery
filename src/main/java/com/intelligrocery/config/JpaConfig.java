package com.intelligrocery.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Enables JPA Auditing so that {@code @CreatedDate} and {@code @LastModifiedDate}
 * fields in {@link com.intelligrocery.entity.BaseEntity} are auto-populated.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
