package com.ecommerce.review.service;

import com.ecommerce.review.domain.Review;
import com.ecommerce.review.dto.CreateReviewRequest;
import com.ecommerce.review.dto.ProductRatingResponse;
import com.ecommerce.review.dto.ReviewResponse;
import com.ecommerce.review.event.ReviewEventPublisher;
import com.ecommerce.review.exception.DuplicateReviewException;
import com.ecommerce.review.exception.ReviewNotFoundException;
import com.ecommerce.review.repository.ReviewRepository;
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

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock private ReviewRepository reviewRepository;
    @Mock private ReviewEventPublisher reviewEventPublisher;

    @InjectMocks
    private ReviewService reviewService;

    private UUID reviewId;
    private UUID productId;
    private UUID userId;
    private Review sampleReview;

    @BeforeEach
    void setUp() {
        reviewId = UUID.randomUUID();
        productId = UUID.randomUUID();
        userId = UUID.randomUUID();
        sampleReview = createSampleReview();
    }

    @Nested
    @DisplayName("createReview")
    class CreateReview {
        @Test
        @DisplayName("should create review successfully")
        void shouldCreateReview() {
            var request = new CreateReviewRequest(productId, userId, 5, "Great!", "Love it");
            when(reviewRepository.findByProductIdAndUserId(productId, userId)).thenReturn(Optional.empty());
            when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
                Review r = inv.getArgument(0);
                r.setId(reviewId);
                r.setCreatedAt(Instant.now());
                r.setUpdatedAt(Instant.now());
                return r;
            });

            ReviewResponse response = reviewService.createReview(request);

            assertThat(response.rating()).isEqualTo(5);
            verify(reviewEventPublisher).publishReviewCreated(any(Review.class));
        }

        @Test
        @DisplayName("should throw on duplicate review for same product/user")
        void shouldThrowOnDuplicateReview() {
            var request = new CreateReviewRequest(productId, userId, 5, "Great!", "Love it");
            when(reviewRepository.findByProductIdAndUserId(productId, userId)).thenReturn(Optional.of(sampleReview));

            assertThatThrownBy(() -> reviewService.createReview(request))
                    .isInstanceOf(DuplicateReviewException.class);
        }
    }

    @Nested
    @DisplayName("getProductRating")
    class GetProductRating {
        @Test
        @DisplayName("should return average rating and count")
        void shouldReturnProductRating() {
            when(reviewRepository.getAverageRatingByProductId(productId)).thenReturn(4.5);
            when(reviewRepository.countByProductId(productId)).thenReturn(10L);

            ProductRatingResponse response = reviewService.getProductRating(productId);

            assertThat(response.averageRating()).isEqualTo(4.5);
            assertThat(response.totalReviews()).isEqualTo(10L);
        }
    }

    @Nested
    @DisplayName("markHelpful")
    class MarkHelpful {
        @Test
        @DisplayName("should increment helpful count")
        void shouldIncrementHelpful() {
            sampleReview.setHelpful(3);
            when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(sampleReview));
            when(reviewRepository.save(any())).thenReturn(sampleReview);

            ReviewResponse response = reviewService.markHelpful(reviewId);

            assertThat(sampleReview.getHelpful()).isEqualTo(4);
        }
    }

    @Nested
    @DisplayName("deleteReview")
    class DeleteReview {
        @Test
        @DisplayName("should throw when review not found")
        void shouldThrowWhenNotFound() {
            when(reviewRepository.existsById(reviewId)).thenReturn(false);

            assertThatThrownBy(() -> reviewService.deleteReview(reviewId))
                    .isInstanceOf(ReviewNotFoundException.class);
        }
    }

    private Review createSampleReview() {
        Review review = new Review();
        review.setId(reviewId);
        review.setProductId(productId);
        review.setUserId(userId);
        review.setRating(5);
        review.setTitle("Great!");
        review.setComment("Love it");
        review.setVerified(true);
        review.setHelpful(0);
        review.setCreatedAt(Instant.now());
        review.setUpdatedAt(Instant.now());
        return review;
    }
}
