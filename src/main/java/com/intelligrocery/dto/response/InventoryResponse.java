package com.intelligrocery.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Outbound representation of an Inventory record.
 */
@Data
@Builder
public class InventoryResponse {
    private Long id;
    private Long productId;
    private String productName;
    private String productSku;
    private Integer quantityInStock;
    private Integer minimumStockLevel;
    private Integer maximumStockLevel;
    private Integer reorderQuantity;
    private String warehouseLocation;
    private boolean lowStock;
    private boolean outOfStock;
    private LocalDateTime updatedAt;
}
