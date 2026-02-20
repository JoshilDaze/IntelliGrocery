package com.intelligrocery.dto.response;

import com.intelligrocery.enums.OrderStatus;
import com.intelligrocery.enums.PaymentMethod;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Outbound representation of a complete Order.
 */
@Data
@Builder
public class OrderResponse {
    private Long id;
    private String orderReference;
    private Long customerId;
    private String customerName;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private String deliveryAddress;
    private String notes;
    private List<OrderItemResponse> items;
    private BigDecimal grandTotal;
    private LocalDateTime orderedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime createdAt;
}
