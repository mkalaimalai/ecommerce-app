package com.ecommerce.review.service;

import com.ecommerce.review.domain.Review;
import com.ecommerce.review.dto.CreateReviewRequest;
import com.ecommerce.review.dto.ProductRatingResponse;
import com.ecommerce.review.dto.ReviewResponse;
import com.ecommerce.review.event.ReviewEventPublisher;
import com.ecommerce.review.exception.DuplicateReviewException;
import com.ecommerce.review.exception.ReviewNotFoundException;
import com.ecommerce.review.repository.ReviewRepository;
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
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewEventPublisher reviewEventPublisher;

    public ReviewResponse createReview(CreateReviewRequest request) {
        // Check for duplicate review
        reviewRepository.findByProductIdAndUserId(request.productId(), request.userId())
                .ifPresent(existing -> {
                    throw new DuplicateReviewException(request.productId(), request.userId());
                });

        Review review = new Review();
        review.setProductId(request.productId());
        review.setUserId(request.userId());
        review.setRating(request.rating());
        review.setTitle(request.title());
        review.setComment(request.comment());

        review = reviewRepository.save(review);
        log.info("Review created for product {} by user {}", request.productId(), request.userId());
        reviewEventPublisher.publishReviewCreated(review);
        return toResponse(review);
    }

    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(UUID id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ReviewNotFoundException(id));
        return toResponse(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByProduct(UUID productId, Pageable pageable) {
        return reviewRepository.findByProductId(productId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByUser(UUID userId, Pageable pageable) {
        return reviewRepository.findByUserId(userId, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductRatingResponse getProductRating(UUID productId) {
        Double averageRating = reviewRepository.getAverageRatingByProductId(productId);
        Long totalReviews = reviewRepository.countByProductId(productId);
        return new ProductRatingResponse(productId, averageRating, totalReviews);
    }

    public ReviewResponse markHelpful(UUID reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
        review.setHelpful(review.getHelpful() + 1);
        review = reviewRepository.save(review);
        return toResponse(review);
    }

    public void deleteReview(UUID id) {
        if (!reviewRepository.existsById(id)) {
            throw new ReviewNotFoundException(id);
        }
        reviewRepository.deleteById(id);
        log.info("Review {} deleted", id);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getProductId(),
                review.getUserId(),
                review.getRating(),
                review.getTitle(),
                review.getComment(),
                review.isVerified(),
                review.getHelpful(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
