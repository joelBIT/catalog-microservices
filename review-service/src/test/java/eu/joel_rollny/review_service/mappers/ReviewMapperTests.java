package eu.joel_rollny.review_service.mappers;

import eu.joel_rollny.review_service.domain.Review;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ReviewMapperTests {

    private ReviewMapper reviewMapper;
    private final LocalDate reviewDate = LocalDate.now();
    private final Review review = new Review();
    private ReviewDTO reviewDTO;

    @BeforeEach
    public void createGames() {
        reviewMapper = new ReviewMapper();

        review.setReviewerName("Karl Kurtz");
        review.setDate(LocalDate.now());
        review.setId(3L);
        review.setHeading("Mega Man");
        review.setRating(5);
        review.setReviewerId(67L);
        review.setReview("Mega Man rules x3");
        review.setGameId(5);

        reviewDTO = new ReviewDTO(3L, "Mega Man rules", "Mega Man", 5, 67L, "Karl Kurtz", 5, reviewDate);
    }

    @Test
    public void shouldConvertReviewToReviewDto() {
        ReviewDTO result = reviewMapper.map(review);

        assertEquals(review.getId(), result.id());
        assertEquals(review.getHeading(), result.heading());
        assertEquals(review.getReview(), result.review());
        assertEquals(review.getReviewerId(), result.reviewerId());
        assertEquals(review.getReviewerName(), result.reviewerName());
        assertEquals(review.getRating(), result.rating());
        assertEquals(review.getGameId(), result.gameId());
        assertEquals(review.getDate(), result.date());
    }

    @Test
    public void shouldConvertReviewDtoToReview() {
        Review result = reviewMapper.map(reviewDTO);

        assertEquals(reviewDTO.id(), result.getId());
        assertEquals(reviewDTO.heading(), result.getHeading());
        assertEquals(reviewDTO.review(), result.getReview());
        assertEquals(reviewDTO.reviewerId(), result.getReviewerId());
        assertEquals(reviewDTO.reviewerName(), result.getReviewerName());
        assertEquals(reviewDTO.rating(), result.getRating());
        assertEquals(reviewDTO.gameId(), result.getGameId());
        assertEquals(reviewDTO.date(), result.getDate());
    }
}
