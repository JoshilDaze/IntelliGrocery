package com.intelligrocery.util;

import com.intelligrocery.dto.response.*;
import com.intelligrocery.entity.*;
import lombok.experimental.UtilityClass;

/**
 * Stateless mapper utility converting domain entities to response DTOs.
 * Centralises mapping logic to avoid repetition (DRY).
 */
@UtilityClass
public class EntityMapper {

    // ── Category ─────────────────────────────────────────────────────────────

    public CategoryResponse toCategoryResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.isActive())
                .productCount(category.getProducts() != null ? category.getProducts().size() : 0)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }

    // ── Product ──────────────────────────────────────────────────────────────

    public ProductResponse toProductResponse(Product product) {
        Inventory inv = product.getInventory();
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .unit(product.getUnit())
                .brand(product.getBrand())
                .active(product.isActive())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .quantityInStock(inv != null ? inv.getQuantityInStock() : 0)
                .lowStock(inv != null && inv.isLowStock())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    // ── Customer ─────────────────────────────────────────────────────────────

    public CustomerResponse toCustomerResponse(Customer customer, long totalOrders) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .city(customer.getCity())
                .pincode(customer.getPincode())
                .loyaltyPoints(customer.getLoyaltyPoints())
                .active(customer.isActive())
                .totalOrders(totalOrders)
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    // ── Order ─────────────────────────────────────────────────────────────────

    public OrderItemResponse toOrderItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .productSku(item.getProduct().getSku())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .discountPercent(item.getDiscountPercent())
                .lineTotal(item.getLineTotal())
                .build();
    }

    public OrderResponse toOrderResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderReference(order.getOrderReference())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getFullName())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .deliveryAddress(order.getDeliveryAddress())
                .notes(order.getNotes())
                .items(order.getItems().stream()
                        .map(EntityMapper::toOrderItemResponse)
                        .toList())
                .grandTotal(order.getGrandTotal())
                .orderedAt(order.getOrderedAt())
                .deliveredAt(order.getDeliveredAt())
                .createdAt(order.getCreatedAt())
                .build();
    }

    // ── Inventory ────────────────────────────────────────────────────────────

    public InventoryResponse toInventoryResponse(Inventory inv) {
        return InventoryResponse.builder()
                .id(inv.getId())
                .productId(inv.getProduct().getId())
                .productName(inv.getProduct().getName())
                .productSku(inv.getProduct().getSku())
                .quantityInStock(inv.getQuantityInStock())
                .minimumStockLevel(inv.getMinimumStockLevel())
                .maximumStockLevel(inv.getMaximumStockLevel())
                .reorderQuantity(inv.getReorderQuantity())
                .warehouseLocation(inv.getWarehouseLocation())
                .lowStock(inv.isLowStock())
                .outOfStock(inv.getQuantityInStock() == 0)
                .updatedAt(inv.getUpdatedAt())
                .build();
    }
}
