package eu.joel_rollny.review_service.repositories;

import eu.joel_rollny.review_service.domain.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ReviewRepositoryTests {

    @Autowired
    private ReviewRepository reviewRepository;

    private final LocalDate reviewDate = LocalDate.now();
    private Review review;

    @BeforeEach
    public void createGames() {
        review = new Review();
        review.setReviewerId(10L);
        review.setGameId(3);
        review.setReviewerName("Hulk");
        review.setDate(reviewDate);
        review.setHeading("Mario Bros rules");
        review.setRating(5);
        review.setReview("Three thumbs up");
    }

    @Test
    public void shouldReturnAllReviewsForGame() {
        reviewRepository.save(review);
        Review anotherReview = new Review();
        anotherReview.setRating(4);
        anotherReview.setGameId(4);
        anotherReview.setDate(reviewDate);
        anotherReview.setReviewerId(4L);
        anotherReview.setReviewerName("Captain England");
        reviewRepository.save(anotherReview);
        List<Review> result = reviewRepository.findAll();

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void shouldReturnReviewById() {
        Review storedReview = reviewRepository.save(review);
        Review retrievedReview = reviewRepository.findById(storedReview.getId()).orElse(null);

        assertNotNull(retrievedReview);
        assertEquals(review.getReviewerName(), retrievedReview.getReviewerName());
        assertEquals(review.getReview(), retrievedReview.getReview());
    }

    @Test
    public void shouldDeleteReview() {
        Review storedReview = reviewRepository.save(review);
        assertNotNull(storedReview);

        reviewRepository.delete(storedReview);
        Review deletedReview = reviewRepository.findById(storedReview.getId()).orElse(null);
        assertNull(deletedReview);
    }

    @Test
    public void shouldCreateReview() {
        List<Review> reviews = reviewRepository.findAll();
        assertNotNull(reviews);
        assertEquals(0, reviews.size());

        reviewRepository.save(review);
        reviews = reviewRepository.findAll();
        assertNotNull(reviews);
        assertEquals(1, reviews.size());
    }

    @Test
    public void shouldUpdateReview() {
        assertNotEquals("Updated review", review.getReview());
        review.setReview("Updated review");
        reviewRepository.save(review);
        assertEquals("Updated review", review.getReview());
    }
}
