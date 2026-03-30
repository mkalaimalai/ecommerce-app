package com.ecommerce.cart.service;

import com.ecommerce.cart.domain.Cart;
import com.ecommerce.cart.domain.CartItem;
import com.ecommerce.cart.domain.CartStatus;
import com.ecommerce.cart.dto.*;
import com.ecommerce.cart.event.CartEventPublisher;
import com.ecommerce.cart.exception.CartItemNotFoundException;
import com.ecommerce.cart.exception.CartNotFoundException;
import com.ecommerce.cart.repository.CartRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final CartEventPublisher cartEventPublisher;
    private final MeterRegistry meterRegistry;

    private Counter cartsCheckedOutCounter;

    @PostConstruct
    void initMetrics() {
        cartsCheckedOutCounter = Counter.builder("carts_checked_out_total")
                .description("Total number of carts checked out")
                .register(meterRegistry);
    }

    public Cart getOrCreateCart(UUID userId) {
        return cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userId(userId)
                            .status(CartStatus.ACTIVE)
                            .build();
                    log.info("Created new cart for user {}", userId);
                    return cartRepository.save(newCart);
                });
    }

    public CartResponse addItem(UUID userId, AddToCartRequest request) {
        Cart cart = getOrCreateCart(userId);

        // Check if product already exists in cart
        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.productId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + request.quantity());
            existingItem.setUnitPrice(request.unitPrice());
        } else {
            CartItem newItem = CartItem.builder()
                    .productId(request.productId())
                    .productName(request.productName())
                    .quantity(request.quantity())
                    .unitPrice(request.unitPrice())
                    .build();
            cart.addItem(newItem);
        }

        cartRepository.save(cart);
        log.info("Added product {} to cart for user {}", request.productId(), userId);
        return toResponse(cart);
    }

    public CartResponse updateItemQuantity(UUID userId, UUID itemId, int quantity) {
        Cart cart = getActiveCart(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Cart item not found: " + itemId));

        item.setQuantity(quantity);
        cartRepository.save(cart);
        log.info("Updated quantity for item {} in cart for user {}", itemId, userId);
        return toResponse(cart);
    }

    public CartResponse removeItem(UUID userId, UUID itemId) {
        Cart cart = getActiveCart(userId);

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new CartItemNotFoundException(
                        "Cart item not found: " + itemId));

        cart.removeItem(item);
        cartRepository.save(cart);
        log.info("Removed item {} from cart for user {}", itemId, userId);
        return toResponse(cart);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(UUID userId) {
        Cart cart = getActiveCart(userId);
        return toResponse(cart);
    }

    public void clearCart(UUID userId) {
        Cart cart = getActiveCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
        log.info("Cleared cart for user {}", userId);
    }

    public CartResponse checkout(UUID userId) {
        Cart cart = getActiveCart(userId);
        cart.setStatus(CartStatus.CHECKED_OUT);
        cartRepository.save(cart);
        cartsCheckedOutCounter.increment();
        cartEventPublisher.publishCartCheckedOut(cart);
        log.info("Cart checked out for user {}", userId);
        return toResponse(cart);
    }

    private Cart getActiveCart(UUID userId) {
        return cartRepository.findByUserIdAndStatus(userId, CartStatus.ACTIVE)
                .orElseThrow(() -> new CartNotFoundException(
                        "Active cart not found for user: " + userId));
    }

    private CartResponse toResponse(Cart cart) {
        var itemResponses = cart.getItems().stream()
                .map(item -> new CartItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())),
                        item.getCreatedAt(),
                        item.getUpdatedAt()
                ))
                .toList();

        BigDecimal totalAmount = itemResponses.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                cart.getUserId(),
                itemResponses,
                totalAmount,
                cart.getStatus()
        );
    }
}
