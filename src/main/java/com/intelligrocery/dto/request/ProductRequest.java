package com.intelligrocery.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Inbound payload for creating or updating a Product.
 */
@Data
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(min = 2, max = 150)
    private String name;

    @NotBlank(message = "SKU is required")
    @Size(max = 50)
    private String sku;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal price;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @Size(max = 30)
    private String unit;

    @Size(max = 100)
    private String brand;

    private boolean active = true;

    // Initial stock quantity when creating a product
    @Min(value = 0, message = "Initial stock cannot be negative")
    private Integer initialStock = 0;

    @Min(value = 0)
    private Integer minimumStockLevel = 10;

    @Min(value = 1)
    private Integer maximumStockLevel = 1000;

    private String warehouseLocation;
}
