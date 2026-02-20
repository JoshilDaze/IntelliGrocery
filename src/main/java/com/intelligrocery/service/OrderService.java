package com.intelligrocery.service;

import com.intelligrocery.dto.request.OrderRequest;
import com.intelligrocery.dto.response.OrderResponse;
import com.intelligrocery.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Business contract for Order management.
 */
public interface OrderService {

    /**
     * Atomically places a new order: validates stock, deducts inventory,
     * persists the order, and awards loyalty points. Rolls back on any failure.
     */
    OrderResponse placeOrder(OrderRequest request);

    OrderResponse getOrderById(Long id);

    OrderResponse getOrderByReference(String reference);

    Page<OrderResponse> getOrdersByCustomer(Long customerId, Pageable pageable);

    Page<OrderResponse> getOrdersByStatus(OrderStatus status, Pageable pageable);

    /**
     * Updates the status of an order (e.g., CONFIRMED → PROCESSING → SHIPPED).
     */
    OrderResponse updateOrderStatus(Long id, OrderStatus newStatus);

    /**
     * Cancels an order and atomically restores inventory.
     */
    OrderResponse cancelOrder(Long id);
}
