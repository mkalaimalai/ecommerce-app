package com.ecommerce.cart.repository;

import com.ecommerce.cart.domain.Cart;
import com.ecommerce.cart.domain.CartItem;
import com.ecommerce.cart.domain.CartStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class CartRepositoryIntegrationTest {

    @Autowired
    private CartRepository cartRepository;

    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
    }

    @Test
    @DisplayName("should find active cart by user ID")
    void shouldFindActiveCart() {
        Cart cart = Cart.builder().userId(userId).status(CartStatus.ACTIVE).build();
        CartItem item = CartItem.builder()
                .productId(UUID.randomUUID())
                .productName("Widget")
                .quantity(2)
                .unitPrice(BigDecimal.TEN)
                .build();
        cart.addItem(item);
        cartRepository.save(cart);

        Optional<Cart> found = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE);

        assertThat(found).isPresent();
        assertThat(found.get().getItems()).hasSize(1);
    }

    @Test
    @DisplayName("should not find checked-out cart as active")
    void shouldNotFindCheckedOutCart() {
        Cart cart = Cart.builder().userId(userId).status(CartStatus.CHECKED_OUT).build();
        cartRepository.save(cart);

        Optional<Cart> found = cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE);

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("should cascade delete cart items")
    void shouldCascadeDeleteItems() {
        Cart cart = Cart.builder().userId(userId).status(CartStatus.ACTIVE).build();
        CartItem item = CartItem.builder()
                .productId(UUID.randomUUID())
                .productName("Widget")
                .quantity(1)
                .unitPrice(BigDecimal.TEN)
                .build();
        cart.addItem(item);
        Cart saved = cartRepository.save(cart);

        saved.getItems().clear();
        cartRepository.save(saved);

        Cart found = cartRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getItems()).isEmpty();
    }
}
