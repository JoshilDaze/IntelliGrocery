package com.intelligrocery.service.impl;

import com.intelligrocery.dto.request.RestockRequest;
import com.intelligrocery.dto.response.InventoryResponse;
import com.intelligrocery.entity.Inventory;
import com.intelligrocery.exception.ResourceNotFoundException;
import com.intelligrocery.repository.InventoryRepository;
import com.intelligrocery.service.InventoryService;
import com.intelligrocery.util.EntityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Concrete implementation of {@link InventoryService}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Override
    @Cacheable(value = "inventory", key = "'product:' + #productId")
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProduct(Long productId) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));
        return EntityMapper.toInventoryResponse(inv);
    }

    @Override
    @Cacheable(value = "inventory", key = "'all'")
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(EntityMapper::toInventoryResponse)
                .toList();
    }

    @Override
    @Cacheable(value = "inventory", key = "'low-stock'")
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockInventory() {
        return inventoryRepository.findAllLowStock().stream()
                .map(EntityMapper::toInventoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getOutOfStockInventory() {
        return inventoryRepository.findAllOutOfStock().stream()
                .map(EntityMapper::toInventoryResponse)
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse restockProduct(RestockRequest request) {
        log.info("Restocking product ID {} with {} units", request.getProductId(), request.getQuantity());

        Inventory inv = inventoryRepository.findByProductId(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", request.getProductId()));

        inv.restoreStock(request.getQuantity());
        Inventory updated = inventoryRepository.save(inv);

        log.info("Product ID {} restocked. New quantity: {}", request.getProductId(),
                updated.getQuantityInStock());

        return EntityMapper.toInventoryResponse(updated);
    }

    @Override
    @Transactional
    @CacheEvict(value = "inventory", allEntries = true)
    public InventoryResponse updateInventoryThresholds(Long productId,
                                                       Integer minLevel,
                                                       Integer maxLevel,
                                                       Integer reorderQty) {
        Inventory inv = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory", "productId", productId));

        if (minLevel != null)   inv.setMinimumStockLevel(minLevel);
        if (maxLevel != null)   inv.setMaximumStockLevel(maxLevel);
        if (reorderQty != null) inv.setReorderQuantity(reorderQty);

        return EntityMapper.toInventoryResponse(inventoryRepository.save(inv));
    }
}
