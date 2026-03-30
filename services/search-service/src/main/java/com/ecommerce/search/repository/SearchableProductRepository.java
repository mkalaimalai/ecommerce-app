package com.ecommerce.search.repository;

import com.ecommerce.search.domain.SearchableProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SearchableProductRepository extends JpaRepository<SearchableProduct, UUID> {

    Page<SearchableProduct> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name, String description, Pageable pageable);

    Page<SearchableProduct> findByCategoryNameIgnoreCase(String categoryName, Pageable pageable);

    Page<SearchableProduct> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    Page<SearchableProduct> findByActiveTrue(Pageable pageable);

    Optional<SearchableProduct> findByProductId(UUID productId);

    void deleteByProductId(UUID productId);
}
