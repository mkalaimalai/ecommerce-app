package com.ecommerce.order.service;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.event.OrderEventPublisher;
import com.ecommerce.order.exception.InvalidOrderStateException;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.repository.OrderRepository;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderEventPublisher orderEventPublisher;

    @Spy
    private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private OrderService orderService;

    private UUID orderId;
    private UUID userId;
    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        orderService.initMetrics();
        orderId = UUID.randomUUID();
        userId = UUID.randomUUID();
        sampleOrder = createSampleOrder();
    }

    @Nested
    @DisplayName("createOrder")
    class CreateOrder {
        @Test
        @DisplayName("should create order with items and calculate total")
        void shouldCreateOrderWithItems() {
            var itemRequest = new OrderItemRequest(UUID.randomUUID(), "Widget", 2, BigDecimal.TEN);
            var request = new CreateOrderRequest(userId, List.of(itemRequest), "123 Main St", "Notes");
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
                Order o = inv.getArgument(0);
                o.setId(orderId);
                o.setCreatedAt(LocalDateTime.now());
                o.setUpdatedAt(LocalDateTime.now());
                return o;
            });

            OrderResponse response = orderService.createOrder(request);

            assertThat(response).isNotNull();
            assertThat(response.userId()).isEqualTo(userId);
            assertThat(response.totalAmount()).isEqualByComparingTo(new BigDecimal("20"));
            assertThat(response.status()).isEqualTo(OrderStatus.PENDING);
            assertThat(response.items()).hasSize(1);

            verify(orderRepository).save(any(Order.class));
            verify(orderEventPublisher).publishOrderCreated(any(Order.class));
        }

        @Test
        @DisplayName("should calculate total from multiple items")
        void shouldCalculateTotalFromMultipleItems() {
            var item1 = new OrderItemRequest(UUID.randomUUID(), "Widget A", 2, BigDecimal.TEN);
            var item2 = new OrderItemRequest(UUID.randomUUID(), "Widget B", 3, new BigDecimal("5.50"));
            var request = new CreateOrderRequest(userId, List.of(item1, item2), "123 Main St", null);
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
                Order o = inv.getArgument(0);
                o.setId(orderId);
                o.setCreatedAt(LocalDateTime.now());
                o.setUpdatedAt(LocalDateTime.now());
                return o;
            });

            OrderResponse response = orderService.createOrder(request);

            assertThat(response.totalAmount()).isEqualByComparingTo(new BigDecimal("36.50"));
            assertThat(response.items()).hasSize(2);
        }
    }

    @Nested
    @DisplayName("getOrderById")
    class GetOrderById {
        @Test
        @DisplayName("should return order when found")
        void shouldReturnOrderWhenFound() {
            when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

            OrderResponse response = orderService.getOrderById(orderId);

            assertThat(response.id()).isEqualTo(orderId);
            assertThat(response.orderNumber()).isEqualTo(sampleOrder.getOrderNumber());
        }

        @Test
        @DisplayName("should throw when order not found")
        void shouldThrowWhenNotFound() {
            when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> orderService.getOrderById(orderId))
                    .isInstanceOf(OrderNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("getOrdersByUser")
    class GetOrdersByUser {
        @Test
        @DisplayName("should return paginated orders for user")
        void shouldReturnPaginatedOrders() {
            var pageable = PageRequest.of(0, 10);
            Page<Order> page = new PageImpl<>(List.of(sampleOrder), pageable, 1);
            when(orderRepository.findByUserId(userId, pageable)).thenReturn(page);

            Page<OrderResponse> result = orderService.getOrdersByUser(userId, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).userId()).isEqualTo(userId);
        }
    }

    @Nested
    @DisplayName("cancelOrder")
    class CancelOrder {
        @Test
        @DisplayName("should cancel PENDING order")
        void shouldCancelPendingOrder() {
            sampleOrder.setStatus(OrderStatus.PENDING);
            when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            OrderResponse response = orderService.cancelOrder(orderId);

            assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
            verify(orderEventPublisher).publishOrderCancelled(any(Order.class));
        }

        @Test
        @DisplayName("should throw when cancelling SHIPPED order")
        void shouldThrowWhenCancellingShippedOrder() {
            sampleOrder.setStatus(OrderStatus.SHIPPED);
            when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

            assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                    .isInstanceOf(InvalidOrderStateException.class)
                    .hasMessageContaining("SHIPPED");
        }

        @Test
        @DisplayName("should throw when cancelling DELIVERED order")
        void shouldThrowWhenCancellingDeliveredOrder() {
            sampleOrder.setStatus(OrderStatus.DELIVERED);
            when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

            assertThatThrownBy(() -> orderService.cancelOrder(orderId))
                    .isInstanceOf(InvalidOrderStateException.class);
        }
    }

    @Nested
    @DisplayName("updateOrderStatus")
    class UpdateOrderStatus {
        @Test
        @DisplayName("should update order status")
        void shouldUpdateOrderStatus() {
            when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            var request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);
            OrderResponse response = orderService.updateOrderStatus(orderId, request);

            assertThat(response.status()).isEqualTo(OrderStatus.CONFIRMED);
            verify(orderEventPublisher).publishOrderStatusChanged(any(Order.class));
        }
    }

    private Order createSampleOrder() {
        Order order = new Order();
        order.setId(orderId);
        order.setUserId(userId);
        order.setOrderNumber("ORD-12345");
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(BigDecimal.TEN);
        order.setShippingAddress("123 Main St");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        OrderItem item = new OrderItem();
        item.setId(UUID.randomUUID());
        item.setProductId(UUID.randomUUID());
        item.setProductName("Test Product");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.TEN);
        item.setSubtotal(BigDecimal.TEN);
        order.addItem(item);

        return order;
    }
}
