package com.ecommerce.search.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "searchable_products")
@Getter
@Setter
@NoArgsConstructor
public class SearchableProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID productId;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    private String categoryName;

    @Column(nullable = false)
    private BigDecimal price;

    private String imageUrl;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant indexedAt;

    @PrePersist
    @PreUpdate
    protected void onIndex() {
        indexedAt = Instant.now();
    }
}
