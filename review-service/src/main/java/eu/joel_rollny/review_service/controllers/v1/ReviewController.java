package eu.joel_rollny.review_service.controllers.v1;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.services.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/{review_id}")
    public ReviewDTO getReview(@PathVariable("review_id") Long id) {
        return reviewService.getReviewById(id);
    }

    @GetMapping
    public ReviewListDTO getReviews(
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15", required = false) int pageSize) {
        return reviewService.getAllReviews(pageNumber, pageSize);
    }

    @GetMapping("/user/{user_id}")
    public ReviewListDTO getReviews(
            @PathVariable("user_id") Long id,
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15", required = false) int pageSize) {
        return reviewService.getReviewsForUser(id, pageNumber, pageSize);
    }

    @GetMapping("/game/{game_id}")
    public ReviewListDTO getReviews(
            @PathVariable("game_id") int gameId,
            @RequestParam(value = "pageNumber", defaultValue = "0", required = false) int pageNumber,
            @RequestParam(value = "pageSize", defaultValue = "15", required = false) int pageSize) {
        return reviewService.getReviewsForGame(gameId, pageNumber, pageSize);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewDTO createReview(@RequestBody @Valid CreateReviewDTO review) {
        return reviewService.addReview(review);
    }

    @DeleteMapping("/{review_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void deleteReview(@PathVariable("review_id") long reviewId) {
        // TODO: Make a check if the user who performs the request has the reviewerId of this review (or is an admin)
        reviewService.deleteReview(reviewId);
    }

    @PutMapping
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public ReviewDTO updateReview(@RequestBody @Valid ReviewDTO review) {
        // TODO: Make a check if the user who performs the request has the reviewerId of this review (or is an admin)
        return reviewService.updateReview(review);
    }
}
