package com.ecommerce.product.service;

import com.ecommerce.product.domain.Product;
import com.ecommerce.product.dto.CreateProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.dto.UpdateProductRequest;
import com.ecommerce.product.event.ProductEventPublisher;
import com.ecommerce.product.exception.ProductNotFoundException;
import com.ecommerce.product.mapper.ProductMapper;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ProductEventPublisher productEventPublisher;

    public ProductResponse createProduct(CreateProductRequest request) {
        Product product = productMapper.toEntity(request);
        if (product.getSku() == null || product.getSku().isBlank()) {
            product.setSku("SKU-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        Product savedProduct = productRepository.save(product);
        log.info("Created product with id: {}", savedProduct.getId());
        productEventPublisher.publishProductCreated(savedProduct);
        return toResponseWithCategory(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return toResponseWithCategory(product);
    }

    public ProductResponse updateProduct(UUID id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        if (request.name() != null) {
            product.setName(request.name());
        }
        if (request.description() != null) {
            product.setDescription(request.description());
        }
        if (request.price() != null) {
            product.setPrice(request.price());
        }
        if (request.categoryId() != null) {
            product.setCategoryId(request.categoryId());
        }
        if (request.imageUrl() != null) {
            product.setImageUrl(request.imageUrl());
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Updated product with id: {}", id);
        productEventPublisher.publishProductUpdated(updatedProduct);
        return toResponseWithCategory(updatedProduct);
    }

    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.setActive(false);
        productRepository.save(product);
        log.info("Soft deleted product with id: {}", id);
        productEventPublisher.publishProductDeleted(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable)
                .map(this::toResponseWithCategory);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(UUID categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable)
                .map(this::toResponseWithCategory);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String name, Pageable pageable) {
        return productRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(this::toResponseWithCategory);
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategoryName(String categoryName, Pageable pageable) {
        return categoryRepository.findByNameIgnoreCase(categoryName)
                .map(cat -> productRepository.findByCategoryId(cat.getId(), pageable)
                        .map(this::toResponseWithCategory))
                .orElse(Page.empty(pageable));
    }

    private ProductResponse toResponseWithCategory(Product product) {
        ProductResponse response = productMapper.toResponse(product);
        if (product.getCategoryId() != null) {
            String categoryName = categoryRepository.findById(product.getCategoryId())
                    .map(cat -> cat.getName())
                    .orElse(null);
            return new ProductResponse(
                    response.id(), response.name(), response.description(), response.sku(),
                    response.price(), response.categoryId(), categoryName, response.imageUrl(),
                    response.active(), response.createdAt(), response.updatedAt()
            );
        }
        return response;
    }
}
