package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.InventoryItem;
import com.ecommerce.inventory.domain.MovementType;
import com.ecommerce.inventory.domain.StockMovement;
import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.event.InventoryEventPublisher;
import com.ecommerce.inventory.exception.InsufficientStockException;
import com.ecommerce.inventory.exception.InventoryNotFoundException;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.StockMovementRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.MultiGauge;
import io.micrometer.core.instrument.Tags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final InventoryEventPublisher inventoryEventPublisher;
    private final MeterRegistry meterRegistry;

    private MultiGauge inventoryGauge;

    @PostConstruct
    void initMetrics() {
        inventoryGauge = MultiGauge.builder("inventory_available_quantity")
                .description("Available inventory quantity per product")
                .register(meterRegistry);
        refreshInventoryGauge();
    }

    @Scheduled(fixedRate = 60000)
    @Transactional(readOnly = true)
    public void refreshInventoryGauge() {
        List<MultiGauge.Row<?>> rows = inventoryRepository.findAll().stream()
                .map(item -> MultiGauge.Row.of(
                        Tags.of("product_id", item.getProductId().toString(),
                                "sku", item.getSku() != null ? item.getSku() : "unknown"),
                        item.getQuantityAvailable()))
                .collect(Collectors.toList());
        inventoryGauge.register(rows, true);
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(UUID productId) {
        InventoryItem item = findByProductId(productId);
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public StockAvailabilityResponse checkAvailability(UUID productId, int quantity) {
        InventoryItem item = findByProductId(productId);
        boolean available = item.getQuantityAvailable() >= quantity;
        return new StockAvailabilityResponse(productId, available, item.getQuantityAvailable());
    }

    public InventoryResponse reserveStock(ReserveStockRequest request) {
        InventoryItem item = findByProductId(request.productId());

        if (item.getQuantityAvailable() < request.quantity()) {
            throw new InsufficientStockException(
                    String.format("Insufficient stock for product %s. Available: %d, Requested: %d",
                            request.productId(), item.getQuantityAvailable(), request.quantity()));
        }

        item.setQuantityAvailable(item.getQuantityAvailable() - request.quantity());
        item.setQuantityReserved(item.getQuantityReserved() + request.quantity());
        inventoryRepository.save(item);

        StockMovement movement = StockMovement.builder()
                .productId(request.productId())
                .movementType(MovementType.RESERVATION)
                .quantity(request.quantity())
                .referenceId(request.orderId())
                .reason("Stock reserved for order " + request.orderId())
                .build();
        stockMovementRepository.save(movement);

        log.info("Reserved {} units for product {} (order {})",
                request.quantity(), request.productId(), request.orderId());

        inventoryEventPublisher.publishStockReserved(item, request.orderId(), request.quantity());

        return toResponse(item);
    }

    public InventoryResponse releaseStock(UUID productId, int quantity, String orderId) {
        InventoryItem item = findByProductId(productId);

        item.setQuantityReserved(item.getQuantityReserved() - quantity);
        item.setQuantityAvailable(item.getQuantityAvailable() + quantity);
        inventoryRepository.save(item);

        StockMovement movement = StockMovement.builder()
                .productId(productId)
                .movementType(MovementType.RELEASE)
                .quantity(quantity)
                .referenceId(orderId)
                .reason("Stock released for order " + orderId)
                .build();
        stockMovementRepository.save(movement);

        log.info("Released {} units for product {} (order {})", quantity, productId, orderId);

        inventoryEventPublisher.publishStockReleased(item, orderId, quantity);

        return toResponse(item);
    }

    public InventoryResponse updateStock(StockUpdateRequest request) {
        InventoryItem item = findByProductId(request.productId());

        switch (request.movementType()) {
            case RESTOCK -> {
                item.setQuantityAvailable(item.getQuantityAvailable() + request.quantity());
                item.setLastRestockedAt(Instant.now());
            }
            case SALE -> {
                if (item.getQuantityAvailable() < request.quantity()) {
                    throw new InsufficientStockException(
                            String.format("Insufficient stock for product %s", request.productId()));
                }
                item.setQuantityAvailable(item.getQuantityAvailable() - request.quantity());
            }
            case RETURN -> item.setQuantityAvailable(item.getQuantityAvailable() + request.quantity());
            case ADJUSTMENT -> item.setQuantityAvailable(request.quantity());
            default -> throw new IllegalArgumentException("Unsupported movement type: " + request.movementType());
        }

        inventoryRepository.save(item);

        StockMovement movement = StockMovement.builder()
                .productId(request.productId())
                .movementType(request.movementType())
                .quantity(request.quantity())
                .reason(request.reason())
                .build();
        stockMovementRepository.save(movement);

        log.info("Updated stock for product {}: type={}, quantity={}",
                request.productId(), request.movementType(), request.quantity());

        if (item.getQuantityAvailable() <= item.getReorderLevel()) {
            inventoryEventPublisher.publishLowStock(item);
        }

        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getItemsBelowReorderLevel() {
        return inventoryRepository.findAll().stream()
                .filter(item -> item.getQuantityAvailable() <= item.getReorderLevel())
                .map(this::toResponse)
                .toList();
    }

    private InventoryItem findByProductId(UUID productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found for product: " + productId));
    }

    private InventoryResponse toResponse(InventoryItem item) {
        return new InventoryResponse(
                item.getId(),
                item.getProductId(),
                item.getSku(),
                item.getQuantityAvailable(),
                item.getQuantityReserved(),
                item.getReorderLevel(),
                item.getReorderQuantity(),
                item.getWarehouseLocation(),
                item.getLastRestockedAt(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
