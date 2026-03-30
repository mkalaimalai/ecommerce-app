package com.ecommerce.inventory.repository;

import com.ecommerce.inventory.domain.InventoryItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class InventoryRepositoryIntegrationTest {

    @Autowired
    private InventoryRepository inventoryRepository;

    @Test
    @DisplayName("should find inventory by product ID")
    void shouldFindByProductId() {
        UUID productId = UUID.randomUUID();
        inventoryRepository.save(createItem(productId, 100));

        Optional<InventoryItem> found = inventoryRepository.findByProductId(productId);

        assertThat(found).isPresent();
        assertThat(found.get().getQuantityAvailable()).isEqualTo(100);
    }

    @Test
    @DisplayName("should return empty when product not in inventory")
    void shouldReturnEmptyWhenNotFound() {
        Optional<InventoryItem> found = inventoryRepository.findByProductId(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("should persist stock update")
    void shouldPersistStockUpdate() {
        UUID productId = UUID.randomUUID();
        InventoryItem saved = inventoryRepository.save(createItem(productId, 50));

        saved.setQuantityAvailable(30);
        saved.setQuantityReserved(20);
        inventoryRepository.save(saved);

        InventoryItem found = inventoryRepository.findByProductId(productId).orElseThrow();
        assertThat(found.getQuantityAvailable()).isEqualTo(30);
        assertThat(found.getQuantityReserved()).isEqualTo(20);
    }

    private InventoryItem createItem(UUID productId, int quantity) {
        InventoryItem item = new InventoryItem();
        item.setProductId(productId);
        item.setSku("SKU-" + UUID.randomUUID().toString().substring(0, 8));
        item.setQuantityAvailable(quantity);
        item.setQuantityReserved(0);
        item.setReorderLevel(10);
        item.setReorderQuantity(50);
        item.setWarehouseLocation("A1");
        return item;
    }
}
