package eu.joel_rollny.review_service.mappers;

import eu.joel_rollny.review_service.domain.Review;
import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public ReviewDTO map(Review review) {
        return new ReviewDTO(
                review.getId(),
                review.getReview(),
                review.getHeading(),
                review.getGameId(),
                review.getReviewerId(),
                review.getReviewerName(),
                review.getRating(),
                review.getDate()
        );
    }

    public Review map(CreateReviewDTO review) {
        Review newReview = new Review();
        newReview.setReviewerName(review.reviewerName());
        newReview.setReviewerId(review.reviewerId());
        newReview.setDate(review.date());
        newReview.setReview(review.review());
        newReview.setHeading(review.heading());
        newReview.setGameId(review.gameId());
        newReview.setRating(review.rating());
        return newReview;
    }

    public Review map(ReviewDTO review) {
        Review updatedReview = new Review();
        updatedReview.setId(review.id());
        updatedReview.setReviewerName(review.reviewerName());
        updatedReview.setReviewerId(review.reviewerId());
        updatedReview.setDate(review.date());
        updatedReview.setReview(review.review());
        updatedReview.setHeading(review.heading());
        updatedReview.setGameId(review.gameId());
        updatedReview.setRating(review.rating());
        return updatedReview;
    }
}
