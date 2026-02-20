package com.intelligrocery.controller;

import com.intelligrocery.dto.request.OrderRequest;
import com.intelligrocery.dto.response.ApiResponse;
import com.intelligrocery.dto.response.OrderResponse;
import com.intelligrocery.enums.OrderStatus;
import com.intelligrocery.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing Order management endpoints.
 */
@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ── POST /v1/orders ──────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @Valid @RequestBody OrderRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(orderService.placeOrder(request)));
    }

    // ── GET /v1/orders/{id} ──────────────────────────────────────────────────

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderById(id)));
    }

    // ── GET /v1/orders/ref/{reference} ──────────────────────────────────────

    @GetMapping("/ref/{reference}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderByReference(
            @PathVariable String reference) {

        return ResponseEntity.ok(ApiResponse.ok(orderService.getOrderByReference(reference)));
    }

    // ── GET /v1/orders/customer/{customerId} ─────────────────────────────────

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrdersByCustomer(
            @PathVariable Long customerId,
            @RequestParam(defaultValue = "0")       int page,
            @RequestParam(defaultValue = "10")      int size) {

        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getOrdersByCustomer(customerId,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    // ── GET /v1/orders?status= ────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<ApiResponse<Page<OrderResponse>>> getOrdersByStatus(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        OrderStatus resolvedStatus = (status != null) ? status : OrderStatus.PENDING;
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.getOrdersByStatus(resolvedStatus,
                        PageRequest.of(page, size, Sort.by("createdAt").descending()))));
    }

    // ── PATCH /v1/orders/{id}/status ─────────────────────────────────────────

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id,
            @RequestParam OrderStatus status) {

        return ResponseEntity.ok(ApiResponse.ok(
                orderService.updateOrderStatus(id, status)));
    }

    // ── PATCH /v1/orders/{id}/cancel ─────────────────────────────────────────

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                orderService.cancelOrder(id), "Order cancelled successfully"));
    }
}
