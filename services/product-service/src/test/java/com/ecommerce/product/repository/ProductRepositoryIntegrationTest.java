package com.ecommerce.product.repository;

import com.ecommerce.product.domain.Product;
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
class ProductRepositoryIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    private UUID categoryId;

    @BeforeEach
    void setUp() {
        categoryId = UUID.randomUUID();
    }

    @Test
    @DisplayName("should find active products")
    void shouldFindActiveProducts() {
        productRepository.save(createProduct("Active Widget", true));
        productRepository.save(createProduct("Deleted Widget", false));

        Page<Product> active = productRepository.findByActiveTrue(PageRequest.of(0, 10));

        assertThat(active.getTotalElements()).isEqualTo(1);
        assertThat(active.getContent().get(0).getName()).isEqualTo("Active Widget");
    }

    @Test
    @DisplayName("should find products by category")
    void shouldFindByCategory() {
        productRepository.save(createProduct("Widget A", true));
        productRepository.save(createProduct("Widget B", true));

        Page<Product> results = productRepository.findByCategoryId(categoryId, PageRequest.of(0, 10));

        assertThat(results.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("should search products by name (case-insensitive)")
    void shouldSearchByName() {
        productRepository.save(createProduct("Blue Widget", true));
        productRepository.save(createProduct("Red Gadget", true));

        Page<Product> results = productRepository.findByNameContainingIgnoreCase("widget", PageRequest.of(0, 10));

        assertThat(results.getTotalElements()).isEqualTo(1);
        assertThat(results.getContent().get(0).getName()).isEqualTo("Blue Widget");
    }

    private Product createProduct(String name, boolean active) {
        Product product = new Product();
        product.setName(name);
        product.setDescription("Test product");
        product.setSku("SKU-" + UUID.randomUUID().toString().substring(0, 8));
        product.setPrice(BigDecimal.TEN);
        product.setCategoryId(categoryId);
        product.setActive(active);
        return product;
    }
}
