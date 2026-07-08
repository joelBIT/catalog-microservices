package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;

public interface ReviewService {
    ReviewDTO addReview(CreateReviewDTO review);
    ReviewDTO updateReview(ReviewDTO review);
    void deleteReview(long reviewId);
    ReviewDTO getReviewById(long reviewId);
    ReviewListDTO getReviews(long userId, int pageNumber, int pageSize);
}
