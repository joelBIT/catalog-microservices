package eu.joel_rollny.review_service.controllers;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.services.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/{review_id}")
    public ReviewDTO getReview(@PathVariable("review_id") Long id) {
        // Make a check if the user who performs the request has the reviewerId of this review
        return reviewService.getReviewById(id);
    }

    @GetMapping("/user/{user_id}")
    public List<ReviewDTO> getReviews(@PathVariable("user_id") Long id) {
        // Extract the reviewerId (userId) from the request token instead of sending it as a request param
        return reviewService.getReviewsForUser(id);
    }

    @GetMapping
    public ReviewListDTO getReviews(
            @RequestParam(value = "gameId") int gameId,
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15", required = false) int pageSize) {
        return reviewService.getReviewsForGame(gameId, pageNumber, pageSize);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDTO createReview(@RequestBody CreateReviewDTO review) {
        return reviewService.addReview(review);
    }

    @DeleteMapping
    public void deleteReview(@RequestParam(value = "reviewId") long reviewId) {
        // Make a check if the user who performs the request has the reviewerId of this review
        reviewService.deleteReview(reviewId);
    }

    @PutMapping
    public ReviewDTO updateReview(@RequestBody ReviewDTO review) {
        // Make a check if the user who performs the request has the reviewerId of this review
        return reviewService.updateReview(review);
    }
}
