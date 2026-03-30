package com.ecommerce.recommendation.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "product_purchases")
@Getter
@Setter
@NoArgsConstructor
public class ProductPurchase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false)
    private String productName;

    private String categoryName;

    @Column(nullable = false)
    private Instant purchasedAt;

    @PrePersist
    protected void onCreate() {
        purchasedAt = Instant.now();
    }
}
