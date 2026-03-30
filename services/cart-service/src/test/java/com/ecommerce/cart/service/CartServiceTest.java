package com.ecommerce.cart.service;

import com.ecommerce.cart.domain.Cart;
import com.ecommerce.cart.domain.CartItem;
import com.ecommerce.cart.domain.CartStatus;
import com.ecommerce.cart.dto.AddToCartRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.event.CartEventPublisher;
import com.ecommerce.cart.exception.CartItemNotFoundException;
import com.ecommerce.cart.exception.CartNotFoundException;
import com.ecommerce.cart.repository.CartRepository;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartEventPublisher cartEventPublisher;
    @Spy private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private CartService cartService;

    private UUID userId;
    private UUID productId;
    private Cart sampleCart;

    @BeforeEach
    void setUp() {
        cartService.initMetrics();
        userId = UUID.randomUUID();
        productId = UUID.randomUUID();
        sampleCart = createSampleCart();
    }

    @Nested
    @DisplayName("getOrCreateCart")
    class GetOrCreateCart {
        @Test
        @DisplayName("should return existing active cart")
        void shouldReturnExistingCart() {
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.of(sampleCart));

            Cart result = cartService.getOrCreateCart(userId);

            assertThat(result.getId()).isEqualTo(sampleCart.getId());
            verify(cartRepository, never()).save(any());
        }

        @Test
        @DisplayName("should create new cart when none exists")
        void shouldCreateNewCart() {
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.empty());
            when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

            Cart result = cartService.getOrCreateCart(userId);

            assertThat(result.getUserId()).isEqualTo(userId);
            assertThat(result.getStatus()).isEqualTo(CartStatus.ACTIVE);
            verify(cartRepository).save(any(Cart.class));
        }
    }

    @Nested
    @DisplayName("addItem")
    class AddItem {
        @Test
        @DisplayName("should add new item to cart")
        void shouldAddNewItem() {
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.of(sampleCart));
            when(cartRepository.save(any(Cart.class))).thenReturn(sampleCart);
            UUID newProductId = UUID.randomUUID();
            var request = new AddToCartRequest(newProductId, "New Product", 1, BigDecimal.TEN);

            CartResponse response = cartService.addItem(userId, request);

            assertThat(response).isNotNull();
            verify(cartRepository).save(any(Cart.class));
        }

        @Test
        @DisplayName("should increment quantity for existing product")
        void shouldIncrementQuantityForExistingProduct() {
            CartItem existingItem = sampleCart.getItems().get(0);
            var request = new AddToCartRequest(existingItem.getProductId(), "Widget", 3, BigDecimal.TEN);
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.of(sampleCart));
            when(cartRepository.save(any(Cart.class))).thenReturn(sampleCart);

            cartService.addItem(userId, request);

            assertThat(existingItem.getQuantity()).isEqualTo(5); // 2 + 3
        }
    }

    @Nested
    @DisplayName("removeItem")
    class RemoveItem {
        @Test
        @DisplayName("should remove existing item from cart")
        void shouldRemoveItem() {
            UUID itemId = sampleCart.getItems().get(0).getId();
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.of(sampleCart));
            when(cartRepository.save(any(Cart.class))).thenReturn(sampleCart);

            cartService.removeItem(userId, itemId);

            assertThat(sampleCart.getItems()).isEmpty();
        }

        @Test
        @DisplayName("should throw when item not found")
        void shouldThrowWhenItemNotFound() {
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.of(sampleCart));

            assertThatThrownBy(() -> cartService.removeItem(userId, UUID.randomUUID()))
                    .isInstanceOf(CartItemNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("checkout")
    class Checkout {
        @Test
        @DisplayName("should set cart status to CHECKED_OUT and publish event")
        void shouldCheckoutCart() {
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.of(sampleCart));
            when(cartRepository.save(any(Cart.class))).thenReturn(sampleCart);

            CartResponse response = cartService.checkout(userId);

            assertThat(sampleCart.getStatus()).isEqualTo(CartStatus.CHECKED_OUT);
            verify(cartEventPublisher).publishCartCheckedOut(any(Cart.class));
        }
    }

    @Nested
    @DisplayName("getCart")
    class GetCart {
        @Test
        @DisplayName("should throw when no active cart")
        void shouldThrowWhenNoActiveCart() {
            when(cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> cartService.getCart(userId))
                    .isInstanceOf(CartNotFoundException.class);
        }
    }

    private Cart createSampleCart() {
        Cart cart = Cart.builder().userId(userId).status(CartStatus.ACTIVE).build();
        cart.setId(UUID.randomUUID());

        CartItem item = CartItem.builder()
                .productId(productId)
                .productName("Widget")
                .quantity(2)
                .unitPrice(BigDecimal.TEN)
                .build();
        item.setId(UUID.randomUUID());
        item.setCreatedAt(Instant.now());
        item.setUpdatedAt(Instant.now());
        cart.addItem(item);

        return cart;
    }
}
