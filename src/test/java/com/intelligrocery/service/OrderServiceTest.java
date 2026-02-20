package com.intelligrocery.service;

import com.intelligrocery.dto.request.OrderItemRequest;
import com.intelligrocery.dto.request.OrderRequest;
import com.intelligrocery.dto.response.OrderResponse;
import com.intelligrocery.entity.*;
import com.intelligrocery.enums.OrderStatus;
import com.intelligrocery.enums.PaymentMethod;
import com.intelligrocery.exception.InsufficientStockException;
import com.intelligrocery.exception.InvalidOperationException;
import com.intelligrocery.exception.ResourceNotFoundException;
import com.intelligrocery.repository.*;
import com.intelligrocery.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock private OrderRepository    orderRepository;
    @Mock private CustomerRepository customerRepository;
    @Mock private ProductRepository  productRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private CustomerService    customerService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Customer customer;
    private Product  product;
    private Inventory inventory;
    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        customer = Customer.builder().id(1L).firstName("Jane").lastName("Doe")
                .email("jane@example.com").active(true).build();

        product = Product.builder().id(10L).name("Whole Milk").sku("MILK-001")
                .price(new BigDecimal("55.00")).active(true).build();

        inventory = Inventory.builder().id(100L).product(product)
                .quantityInStock(50).minimumStockLevel(5).maximumStockLevel(500).build();
        product.setInventory(inventory);

        OrderItemRequest itemReq = new OrderItemRequest();
        itemReq.setProductId(10L);
        itemReq.setQuantity(3);
        itemReq.setDiscountPercent(BigDecimal.ZERO);

        orderRequest = new OrderRequest();
        orderRequest.setCustomerId(1L);
        orderRequest.setPaymentMethod(PaymentMethod.CASH);
        orderRequest.setItems(List.of(itemReq));
    }

    @Test
    @DisplayName("Should place order successfully and deduct inventory")
    void placeOrder_WhenStockAvailable_ShouldSucceed() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findByIdWithInventory(10L)).thenReturn(Optional.of(product));
        when(inventoryRepository.save(any())).thenReturn(inventory);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setId(99L);
            return o;
        });

        OrderResponse response = orderService.placeOrder(orderRequest);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(inventory.getQuantityInStock()).isEqualTo(47); // 50 - 3

        verify(inventoryRepository).save(inventory);
        verify(customerService).addLoyaltyPoints(eq(1L), anyInt());
    }

    @Test
    @DisplayName("Should throw InsufficientStockException when stock is too low")
    void placeOrder_WhenInsufficientStock_ShouldThrow() {
        inventory.setQuantityInStock(2); // Only 2 available, requesting 3

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(productRepository.findByIdWithInventory(10L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.placeOrder(orderRequest))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock");

        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for non-existent customer")
    void placeOrder_WhenCustomerNotFound_ShouldThrow() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder(orderRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Customer");
    }

    @Test
    @DisplayName("Should restore inventory when order is cancelled")
    void cancelOrder_WhenCancellable_ShouldRestoreStock() {
        Order order = Order.builder().id(99L).orderReference("IG-TEST-001")
                .customer(customer).status(OrderStatus.PENDING).build();

        OrderItem item = OrderItem.builder().id(1L).product(product).quantity(3)
                .unitPrice(new BigDecimal("55.00")).discountPercent(BigDecimal.ZERO).build();
        order.addItem(item);

        when(orderRepository.findByIdWithItems(99L)).thenReturn(Optional.of(order));
        when(inventoryRepository.findByProductId(10L)).thenReturn(Optional.of(inventory));
        when(inventoryRepository.save(any())).thenReturn(inventory);
        when(orderRepository.save(any())).thenReturn(order);

        int stockBefore = inventory.getQuantityInStock(); // 50
        orderService.cancelOrder(99L);

        assertThat(inventory.getQuantityInStock()).isEqualTo(stockBefore + 3);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Should throw InvalidOperationException when cancelling delivered order")
    void cancelOrder_WhenDelivered_ShouldThrow() {
        Order order = Order.builder().id(99L).status(OrderStatus.DELIVERED).build();
        when(orderRepository.findByIdWithItems(99L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(99L))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("DELIVERED");
    }
}
