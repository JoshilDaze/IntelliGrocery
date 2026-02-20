package com.intelligrocery.service;

import com.intelligrocery.dto.request.RestockRequest;
import com.intelligrocery.dto.response.InventoryResponse;

import java.util.List;

/**
 * Business contract for Inventory management.
 */
public interface InventoryService {

    InventoryResponse getInventoryByProduct(Long productId);

    List<InventoryResponse> getAllInventory();

    List<InventoryResponse> getLowStockInventory();

    List<InventoryResponse> getOutOfStockInventory();

    InventoryResponse restockProduct(RestockRequest request);

    InventoryResponse updateInventoryThresholds(Long productId,
                                                Integer minLevel,
                                                Integer maxLevel,
                                                Integer reorderQty);
}
