package com.ecommerce.recommendation.repository;

import com.ecommerce.recommendation.domain.ProductPurchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductPurchaseRepository extends JpaRepository<ProductPurchase, UUID> {

    List<ProductPurchase> findByUserId(UUID userId);
}
