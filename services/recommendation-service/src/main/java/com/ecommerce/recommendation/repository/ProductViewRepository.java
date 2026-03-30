package com.ecommerce.recommendation.repository;

import com.ecommerce.recommendation.domain.ProductView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProductViewRepository extends JpaRepository<ProductView, UUID> {

    Page<ProductView> findByUserId(UUID userId, Pageable pageable);

    List<ProductView> findTop10ByUserIdOrderByViewedAtDesc(UUID userId);

    @Query("SELECT pv.productId, pv.productName, pv.categoryName, COUNT(pv) as viewCount " +
            "FROM ProductView pv " +
            "GROUP BY pv.productId, pv.productName, pv.categoryName " +
            "ORDER BY viewCount DESC")
    List<Object[]> findMostViewedProducts(@Param("limit") Pageable pageable);
}
