package com.intelligrocery.service.impl;

import com.intelligrocery.dto.request.OrderItemRequest;
import com.intelligrocery.dto.request.OrderRequest;
import com.intelligrocery.dto.response.OrderResponse;
import com.intelligrocery.entity.*;
import com.intelligrocery.enums.OrderStatus;
import com.intelligrocery.exception.InsufficientStockException;
import com.intelligrocery.exception.InvalidOperationException;
import com.intelligrocery.exception.ResourceNotFoundException;
import com.intelligrocery.repository.*;
import com.intelligrocery.service.CustomerService;
import com.intelligrocery.service.OrderService;
import com.intelligrocery.util.EntityMapper;
import com.intelligrocery.util.OrderReferenceGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Concrete implementation of {@link OrderService}.
 * <p>
 * Order placement is fully atomic: if any product is out of stock or any
 * persistence fails, the entire transaction rolls back, leaving no partial state.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final Set<OrderStatus> CANCELLABLE_STATUSES =
            Set.of(OrderStatus.PENDING, OrderStatus.CONFIRMED);

    private static final int LOYALTY_POINTS_PER_ORDER = 10;

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final CustomerService customerService;

    /**
     * Places a new order atomically.
     * Steps:
     *   1. Validate customer exists.
     *   2. For each line item, validate product and stock availability.
     *   3. Deduct stock from inventory.
     *   4. Persist Order + OrderItems.
     *   5. Award loyalty points.
     * On any failure → full rollback via @Transactional.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse placeOrder(OrderRequest request) {
        log.info("Placing order for customer ID: {}", request.getCustomerId());

        // Step 1 – Validate customer
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", request.getCustomerId()));

        if (!customer.isActive()) {
            throw new InvalidOperationException("Cannot place order for inactive customer");
        }

        // Step 2 + 3 – Build order with items, validate & deduct stock
        Order order = Order.builder()
                .orderReference(OrderReferenceGenerator.generate())
                .customer(customer)
                .status(OrderStatus.CONFIRMED)
                .paymentMethod(request.getPaymentMethod())
                .deliveryAddress(request.getDeliveryAddress() != null
                        ? request.getDeliveryAddress()
                        : customer.getAddress())
                .notes(request.getNotes())
                .orderedAt(LocalDateTime.now())
                .build();

        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findByIdWithInventory(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemReq.getProductId()));

            if (!product.isActive()) {
                throw new InvalidOperationException(
                        "Product '" + product.getName() + "' is not available for purchase");
            }

            Inventory inventory = product.getInventory();
            if (inventory == null || inventory.getQuantityInStock() < itemReq.getQuantity()) {
                int available = inventory == null ? 0 : inventory.getQuantityInStock();
                throw new InsufficientStockException(
                        product.getId(), itemReq.getQuantity(), available);
            }

            // Deduct stock (atomic within transaction)
            inventory.deductStock(itemReq.getQuantity());
            inventoryRepository.save(inventory);

            OrderItem item = OrderItem.builder()
                    .product(product)
                    .quantity(itemReq.getQuantity())
                    .unitPrice(product.getPrice())
                    .discountPercent(itemReq.getDiscountPercent())
                    .build();

            order.addItem(item);
        }

        // Step 4 – Persist
        Order savedOrder = orderRepository.save(order);

        // Step 5 – Award loyalty points (non-critical, included in same transaction)
        customerService.addLoyaltyPoints(customer.getId(), LOYALTY_POINTS_PER_ORDER);

        log.info("Order placed successfully. Reference: {}, Total: {}",
                savedOrder.getOrderReference(), savedOrder.getGrandTotal());

        return EntityMapper.toOrderResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
        return EntityMapper.toOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderByReference(String reference) {
        Order order = orderRepository.findByOrderReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "reference", reference));
        return EntityMapper.toOrderResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByCustomer(Long customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(customerId, pageable)
                .map(EntityMapper::toOrderResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable)
                .map(EntityMapper::toOrderResponse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

        validateStatusTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);

        if (newStatus == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }

        log.info("Order {} status updated: {} → {}", order.getOrderReference(),
                order.getStatus(), newStatus);

        return EntityMapper.toOrderResponse(orderRepository.save(order));
    }

    /**
     * Cancels an order and atomically restores all inventory deducted during placement.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderResponse cancelOrder(Long id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));

        if (!CANCELLABLE_STATUSES.contains(order.getStatus())) {
            throw new InvalidOperationException(
                    "Order in status " + order.getStatus() + " cannot be cancelled");
        }

        // Restore inventory for each line item
        for (OrderItem item : order.getItems()) {
            inventoryRepository.findByProductId(item.getProduct().getId())
                    .ifPresent(inv -> {
                        inv.restoreStock(item.getQuantity());
                        inventoryRepository.save(inv);
                        log.debug("Restored {} units for product ID {}",
                                item.getQuantity(), item.getProduct().getId());
                    });
        }

        order.setStatus(OrderStatus.CANCELLED);
        log.info("Order {} cancelled", order.getOrderReference());

        return EntityMapper.toOrderResponse(orderRepository.save(order));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        // Simple linear flow guard
        if (current == OrderStatus.DELIVERED || current == OrderStatus.CANCELLED
                || current == OrderStatus.REFUNDED) {
            throw new InvalidOperationException(
                    "Cannot change status of a " + current + " order");
        }
    }
}
