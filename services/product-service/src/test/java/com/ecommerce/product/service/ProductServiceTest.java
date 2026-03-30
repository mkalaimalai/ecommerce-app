package com.ecommerce.product.service;

import com.ecommerce.product.domain.Category;
import com.ecommerce.product.domain.Product;
import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.UpdateProductRequest;
import com.ecommerce.product.event.ProductEventPublisher;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ProductMapper productMapper;
    @Mock private ProductEventPublisher productEventPublisher;

    @InjectMocks
    private ProductService productService;

    private UUID productId;
    private UUID categoryId;
    private Product sampleProduct;
    private ProductResponse sampleResponse;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        categoryId = UUID.randomUUID();
        sampleProduct = createSampleProduct();
        sampleResponse = new ProductResponse(productId, "Widget", "A widget", "SKU-12345",
                BigDecimal.TEN, categoryId, "Electronics", "/img.png", true,
                Instant.now(), Instant.now());
    }

    @Nested
    @DisplayName("createProduct")
    class CreateProduct {
        @Test
        @DisplayName("should create product with generated SKU when not provided")
        void shouldCreateProductWithGeneratedSku() {
            var request = new CreateProductRequest("Widget", "A widget", null, BigDecimal.TEN, categoryId, "/img.png");
            Product productWithoutSku = new Product();
            productWithoutSku.setSku(null);
            when(productMapper.toEntity(request)).thenReturn(productWithoutSku);
            when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
                Product p = inv.getArgument(0);
                p.setId(productId);
                return p;
            });
            when(productMapper.toResponse(any())).thenReturn(sampleResponse);

            ProductResponse response = productService.createProduct(request);

            assertThat(response).isNotNull();
            verify(productRepository).save(any(Product.class));
            verify(productEventPublisher).publishProductCreated(any(Product.class));
        }

        @Test
        @DisplayName("should preserve SKU when provided")
        void shouldPreserveSkuWhenProvided() {
            var request = new CreateProductRequest("Widget", "A widget", "CUSTOM-SKU", BigDecimal.TEN, categoryId, "/img.png");
            Product product = new Product();
            product.setSku("CUSTOM-SKU");
            when(productMapper.toEntity(request)).thenReturn(product);
            when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
                Product p = inv.getArgument(0);
                p.setId(productId);
                return p;
            });
            when(productMapper.toResponse(any())).thenReturn(sampleResponse);

            productService.createProduct(request);

            verify(productRepository).save(argThat(p -> "CUSTOM-SKU".equals(p.getSku())));
        }
    }

    @Nested
    @DisplayName("getProductById")
    class GetProductById {
        @Test
        @DisplayName("should return product when found")
        void shouldReturnProduct() {
            when(productRepository.findById(productId)).thenReturn(Optional.of(sampleProduct));
            when(productMapper.toResponse(sampleProduct)).thenReturn(sampleResponse);

            ProductResponse response = productService.getProductById(productId);

            assertThat(response.id()).isEqualTo(productId);
        }

        @Test
        @DisplayName("should throw when product not found")
        void shouldThrowWhenNotFound() {
            when(productRepository.findById(productId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.getProductById(productId))
                    .isInstanceOf(ProductNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("updateProduct")
    class UpdateProduct {
        @Test
        @DisplayName("should update only non-null fields")
        void shouldUpdateOnlyNonNullFields() {
            when(productRepository.findById(productId)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
            when(productMapper.toResponse(any())).thenReturn(sampleResponse);

            var request = new UpdateProductRequest("New Name", null, null, null, null);
            productService.updateProduct(productId, request);

            verify(productRepository).save(argThat(p -> "New Name".equals(p.getName())));
            verify(productEventPublisher).publishProductUpdated(any(Product.class));
        }
    }

    @Nested
    @DisplayName("deleteProduct")
    class DeleteProduct {
        @Test
        @DisplayName("should soft-delete product")
        void shouldSoftDeleteProduct() {
            when(productRepository.findById(productId)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.deleteProduct(productId);

            verify(productRepository).save(argThat(p -> !p.isActive()));
            verify(productEventPublisher).publishProductDeleted(any(Product.class));
        }
    }

    @Nested
    @DisplayName("getAllProducts")
    class GetAllProducts {
        @Test
        @DisplayName("should return active products paginated")
        void shouldReturnActiveProducts() {
            var pageable = PageRequest.of(0, 10);
            Page<Product> page = new PageImpl<>(List.of(sampleProduct), pageable, 1);
            when(productRepository.findByActiveTrue(pageable)).thenReturn(page);
            when(productMapper.toResponse(any())).thenReturn(sampleResponse);

            Page<ProductResponse> result = productService.getAllProducts(pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    private Product createSampleProduct() {
        Product product = new Product();
        product.setId(productId);
        product.setName("Widget");
        product.setDescription("A widget");
        product.setSku("SKU-12345");
        product.setPrice(BigDecimal.TEN);
        product.setCategoryId(categoryId);
        product.setActive(true);
        return product;
    }
}
