package com.ecommerce.inventory.service;

import com.ecommerce.inventory.domain.InventoryItem;
import com.ecommerce.inventory.domain.MovementType;
import com.ecommerce.inventory.dto.*;
import com.ecommerce.inventory.event.InventoryEventPublisher;
import com.ecommerce.inventory.exception.InsufficientStockException;
import com.ecommerce.inventory.exception.InventoryNotFoundException;
import com.ecommerce.inventory.repository.InventoryRepository;
import com.ecommerce.inventory.repository.StockMovementRepository;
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

import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock private InventoryRepository inventoryRepository;
    @Mock private StockMovementRepository stockMovementRepository;
    @Mock private InventoryEventPublisher inventoryEventPublisher;
    @Spy private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private InventoryService inventoryService;

    private UUID productId;
    private InventoryItem sampleItem;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        sampleItem = createSampleItem();
        when(inventoryRepository.findAll()).thenReturn(Collections.emptyList());
        inventoryService.initMetrics();
    }

    @Nested
    @DisplayName("reserveStock")
    class ReserveStock {
        @Test
        @DisplayName("should reserve stock when sufficient quantity available")
        void shouldReserveWhenSufficient() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            when(inventoryRepository.save(any())).thenReturn(sampleItem);
            when(stockMovementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            var request = new ReserveStockRequest(productId, 5, "order-123");

            InventoryResponse response = inventoryService.reserveStock(request);

            assertThat(sampleItem.getQuantityAvailable()).isEqualTo(95);
            assertThat(sampleItem.getQuantityReserved()).isEqualTo(5);
            verify(inventoryEventPublisher).publishStockReserved(any(), eq("order-123"), eq(5));
        }

        @Test
        @DisplayName("should throw when insufficient stock")
        void shouldThrowWhenInsufficient() {
            sampleItem.setQuantityAvailable(3);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            var request = new ReserveStockRequest(productId, 10, "order-123");

            assertThatThrownBy(() -> inventoryService.reserveStock(request))
                    .isInstanceOf(InsufficientStockException.class)
                    .hasMessageContaining("Insufficient stock");
        }
    }

    @Nested
    @DisplayName("releaseStock")
    class ReleaseStock {
        @Test
        @DisplayName("should release reserved stock back to available")
        void shouldReleaseStock() {
            sampleItem.setQuantityReserved(10);
            sampleItem.setQuantityAvailable(90);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            when(inventoryRepository.save(any())).thenReturn(sampleItem);
            when(stockMovementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            inventoryService.releaseStock(productId, 5, "order-123");

            assertThat(sampleItem.getQuantityAvailable()).isEqualTo(95);
            assertThat(sampleItem.getQuantityReserved()).isEqualTo(5);
            verify(inventoryEventPublisher).publishStockReleased(any(), eq("order-123"), eq(5));
        }
    }

    @Nested
    @DisplayName("updateStock")
    class UpdateStock {
        @Test
        @DisplayName("should handle RESTOCK movement")
        void shouldHandleRestock() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            when(inventoryRepository.save(any())).thenReturn(sampleItem);
            when(stockMovementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            var request = new StockUpdateRequest(productId, 50, MovementType.RESTOCK, "Restocking");

            inventoryService.updateStock(request);

            assertThat(sampleItem.getQuantityAvailable()).isEqualTo(150);
            assertThat(sampleItem.getLastRestockedAt()).isNotNull();
        }

        @Test
        @DisplayName("should handle SALE movement")
        void shouldHandleSale() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            when(inventoryRepository.save(any())).thenReturn(sampleItem);
            when(stockMovementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            var request = new StockUpdateRequest(productId, 10, MovementType.SALE, "Sale");

            inventoryService.updateStock(request);

            assertThat(sampleItem.getQuantityAvailable()).isEqualTo(90);
        }

        @Test
        @DisplayName("should throw on SALE with insufficient stock")
        void shouldThrowOnSaleWithInsufficientStock() {
            sampleItem.setQuantityAvailable(5);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            var request = new StockUpdateRequest(productId, 10, MovementType.SALE, "Sale");

            assertThatThrownBy(() -> inventoryService.updateStock(request))
                    .isInstanceOf(InsufficientStockException.class);
        }

        @Test
        @DisplayName("should handle ADJUSTMENT movement")
        void shouldHandleAdjustment() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            when(inventoryRepository.save(any())).thenReturn(sampleItem);
            when(stockMovementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            var request = new StockUpdateRequest(productId, 42, MovementType.ADJUSTMENT, "Manual count");

            inventoryService.updateStock(request);

            assertThat(sampleItem.getQuantityAvailable()).isEqualTo(42);
        }

        @Test
        @DisplayName("should publish low stock event when below reorder level")
        void shouldPublishLowStockEvent() {
            sampleItem.setQuantityAvailable(15);
            sampleItem.setReorderLevel(20);
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));
            when(inventoryRepository.save(any())).thenReturn(sampleItem);
            when(stockMovementRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
            var request = new StockUpdateRequest(productId, 5, MovementType.SALE, "Sale");

            inventoryService.updateStock(request);

            verify(inventoryEventPublisher).publishLowStock(any(InventoryItem.class));
        }
    }

    @Nested
    @DisplayName("checkAvailability")
    class CheckAvailability {
        @Test
        @DisplayName("should return available=true when sufficient stock")
        void shouldReturnAvailableTrue() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));

            StockAvailabilityResponse response = inventoryService.checkAvailability(productId, 50);

            assertThat(response.available()).isTrue();
            assertThat(response.quantityAvailable()).isEqualTo(100);
        }

        @Test
        @DisplayName("should return available=false when insufficient stock")
        void shouldReturnAvailableFalse() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.of(sampleItem));

            StockAvailabilityResponse response = inventoryService.checkAvailability(productId, 200);

            assertThat(response.available()).isFalse();
        }
    }

    @Nested
    @DisplayName("getInventory")
    class GetInventory {
        @Test
        @DisplayName("should throw when product not found")
        void shouldThrowWhenNotFound() {
            when(inventoryRepository.findByProductId(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> inventoryService.getInventory(productId))
                    .isInstanceOf(InventoryNotFoundException.class);
        }
    }

    private InventoryItem createSampleItem() {
        InventoryItem item = new InventoryItem();
        item.setId(UUID.randomUUID());
        item.setProductId(productId);
        item.setSku("SKU-001");
        item.setQuantityAvailable(100);
        item.setQuantityReserved(0);
        item.setReorderLevel(10);
        item.setReorderQuantity(50);
        item.setWarehouseLocation("A1");
        item.setCreatedAt(Instant.now());
        item.setUpdatedAt(Instant.now());
        return item;
    }
}
