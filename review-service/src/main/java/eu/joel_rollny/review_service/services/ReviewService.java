package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;

import java.util.List;

public interface ReviewService {
    ReviewDTO addReview(CreateReviewDTO review);
    ReviewDTO updateReview(ReviewDTO review);
    void deleteReview(long reviewId);
    ReviewDTO getReviewById(long reviewId);
    List<ReviewDTO> getReviewsForUser(long userId);
    ReviewListDTO getReviewsForGame(int gameId, int pageNumber, int pageSize);
}
