package eu.joel_rollny.review_service.controllers.v1;

import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.dto.UpdateReviewDTO;
import eu.joel_rollny.review_service.services.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static eu.joel_rollny.review_service.utils.ReviewUtils.REVIEWS_ENDPOINT;

@RestController
@Validated
@RequestMapping(REVIEWS_ENDPOINT)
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
    public ReviewDTO createReview(@RequestBody @Valid CreateReviewDTO review, @AuthenticationPrincipal Jwt jwt) {
        if (jwt.getSubject() == null) {
            return reviewService.addReview(review, null);   // Anyone is allowed to create reviews, even unauthenticated requests
        }
        return reviewService.addReview(review, userId(jwt));
    }

    @DeleteMapping("/{review_id}")
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public void deleteReview(@PathVariable("review_id") long reviewId, @AuthenticationPrincipal Jwt jwt) {
        reviewService.deleteReview(reviewId, userId(jwt));
    }

    @PutMapping
    @PreAuthorize("hasAuthority('SCOPE_api.write')")
    public ReviewDTO updateReview(@RequestBody @Valid UpdateReviewDTO review, @AuthenticationPrincipal Jwt jwt) {
        return reviewService.updateReview(review, userId(jwt));
    }

    /**
     * The "sub" claim of the internal JWT is the user ID. A token without a numeric subject (for example a
     * client-credentials token, whose subject is a client id) does not belong to a user and is refused.
     */
    private static Long userId(Jwt jwt) {
        try {
            return Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException e) {
            throw new AccessDeniedException("Token does not belong to a user");
        }
    }
}
