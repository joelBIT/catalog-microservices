package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.dto.UpdateReviewDTO;

public interface ReviewService {
    ReviewDTO addReview(CreateReviewDTO review, long userId, String reviewerName);
    ReviewDTO updateReview(UpdateReviewDTO review, long userId);
    void deleteReview(long reviewId, long userId);
    ReviewDTO getReviewById(long reviewId);
    ReviewListDTO getAllReviews(int pageNumber, int pageSize);
    ReviewListDTO getReviewsForUser(long userId, int pageNumber, int pageSize);
    ReviewListDTO getReviewsForGame(int gameId, int pageNumber, int pageSize);
}
