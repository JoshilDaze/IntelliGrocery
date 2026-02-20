package com.intelligrocery.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Outbound representation of a Product, including live stock snapshot.
 */
@Data
@Builder
public class ProductResponse {
    private Long id;
    private String name;
    private String sku;
    private String description;
    private BigDecimal price;
    private String unit;
    private String brand;
    private boolean active;
    private Long categoryId;
    private String categoryName;
    private Integer quantityInStock;
    private boolean lowStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
