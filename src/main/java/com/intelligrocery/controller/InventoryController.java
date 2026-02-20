package com.intelligrocery.controller;

import com.intelligrocery.dto.request.RestockRequest;
import com.intelligrocery.dto.response.ApiResponse;
import com.intelligrocery.dto.response.InventoryResponse;
import com.intelligrocery.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing Inventory management endpoints.
 * Mostly restricted to ADMIN / MANAGER / STAFF roles.
 */
@RestController
@RequestMapping("/v1/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
public class InventoryController {

    private final InventoryService inventoryService;

    // ── GET /v1/inventory ────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventory() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getAllInventory()));
    }

    // ── GET /v1/inventory/product/{productId} ────────────────────────────────

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<InventoryResponse>> getByProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                ApiResponse.ok(inventoryService.getInventoryByProduct(productId)));
    }

    // ── GET /v1/inventory/low-stock ──────────────────────────────────────────

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getLowStock() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getLowStockInventory()));
    }

    // ── GET /v1/inventory/out-of-stock ───────────────────────────────────────

    @GetMapping("/out-of-stock")
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getOutOfStock() {
        return ResponseEntity.ok(ApiResponse.ok(inventoryService.getOutOfStockInventory()));
    }

    // ── POST /v1/inventory/restock ───────────────────────────────────────────

    @PostMapping("/restock")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<InventoryResponse>> restockProduct(
            @Valid @RequestBody RestockRequest request) {

        return ResponseEntity.ok(ApiResponse.ok(
                inventoryService.restockProduct(request), "Product restocked successfully"));
    }

    // ── PATCH /v1/inventory/{productId}/thresholds ───────────────────────────

    @PatchMapping("/{productId}/thresholds")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse<InventoryResponse>> updateThresholds(
            @PathVariable Long productId,
            @RequestParam(required = false) Integer minLevel,
            @RequestParam(required = false) Integer maxLevel,
            @RequestParam(required = false) Integer reorderQty) {

        return ResponseEntity.ok(ApiResponse.ok(
                inventoryService.updateInventoryThresholds(productId, minLevel, maxLevel, reorderQty)));
    }
}
