package com.ecommerce.order.repository;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class OrderRepositoryIntegrationTest {

    @Autowired
    private OrderRepository orderRepository;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("should save and retrieve order with items")
    void shouldSaveAndRetrieveOrder() {
        Order order = createOrder("ORD-001", OrderStatus.PENDING);
        Order saved = orderRepository.save(order);

        Order found = orderRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getOrderNumber()).isEqualTo("ORD-001");
        assertThat(found.getItems()).hasSize(1);
        assertThat(found.getItems().get(0).getProductName()).isEqualTo("Widget");
    }

    @Test
    @DisplayName("should find orders by user ID with pagination")
    void shouldFindByUserId() {
        orderRepository.save(createOrder("ORD-001", OrderStatus.PENDING));
        orderRepository.save(createOrder("ORD-002", OrderStatus.CONFIRMED));

        Page<Order> page = orderRepository.findByUserId(userId, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("should find order by order number")
    void shouldFindByOrderNumber() {
        orderRepository.save(createOrder("ORD-UNIQUE", OrderStatus.PENDING));

        Order found = orderRepository.findByOrderNumber("ORD-UNIQUE").orElseThrow();

        assertThat(found.getUserId()).isEqualTo(userId);
    }

    @Test
    @DisplayName("should cascade save order items")
    void shouldCascadeItems() {
        Order order = createOrder("ORD-CASCADE", OrderStatus.PENDING);
        OrderItem item2 = new OrderItem();
        item2.setProductId(UUID.randomUUID());
        item2.setProductName("Widget 2");
        item2.setQuantity(3);
        item2.setUnitPrice(new BigDecimal("5.00"));
        item2.setSubtotal(new BigDecimal("15.00"));
        order.addItem(item2);

        Order saved = orderRepository.save(order);

        assertThat(saved.getItems()).hasSize(2);
    }

    private Order createOrder(String orderNumber, OrderStatus status) {
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(orderNumber);
        order.setStatus(status);
        order.setTotalAmount(BigDecimal.TEN);
        order.setShippingAddress("123 Main St");

        OrderItem item = new OrderItem();
        item.setProductId(UUID.randomUUID());
        item.setProductName("Widget");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.TEN);
        item.setSubtotal(BigDecimal.TEN);
        order.addItem(item);

        return order;
    }
}
