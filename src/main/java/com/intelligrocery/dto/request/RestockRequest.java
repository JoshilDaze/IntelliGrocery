package com.intelligrocery.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Payload to restock (add quantity to) a product's inventory.
 */
@Data
public class RestockRequest {

    @NotNull
    private Long productId;

    @NotNull
    @Min(value = 1, message = "Restock quantity must be at least 1")
    private Integer quantity;

    private String notes;
}
