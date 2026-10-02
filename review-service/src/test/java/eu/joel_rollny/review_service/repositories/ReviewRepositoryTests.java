package eu.joel_rollny.review_service.repositories;

import eu.joel_rollny.review_service.domain.Review;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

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
    public void createReviews() {
        review = new Review();
        review.setReviewerId(10L);
        review.setGameId(3);
        review.setReviewerName("Hulk");
        review.setDate(reviewDate);
        review.setHeading("Mario Bros rules");
        review.setRating(5);
        review.setReview("Three thumbs up");
        reviewRepository.save(review);

        Review anotherReview = new Review();
        anotherReview.setRating(4);
        anotherReview.setGameId(4);
        anotherReview.setDate(reviewDate);
        anotherReview.setReviewerId(4L);
        anotherReview.setReviewerName("Captain England");
        reviewRepository.save(anotherReview);
    }

    @Test
    public void shouldReturnAllReviews() {
        Pageable pageable = PageRequest.of(0, 15);
        Page<Review> result = reviewRepository.findAll(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }

    @Test
    public void shouldReturnAllReviewsForReviewer() {
        Pageable pageable = PageRequest.of(0, 15);
        Page<Review> result = reviewRepository.findAllByReviewerId(4L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    public void shouldReturnAllReviewsForGame() {
        Pageable pageable = PageRequest.of(0, 15);
        Page<Review> result = reviewRepository.findAllByGameId(3, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
    }

    @Test
    public void shouldReturnReviewById() {
        Review retrievedReview = reviewRepository.findById(review.getId()).orElse(null);

        assertNotNull(retrievedReview);
        assertEquals(review.getReviewerName(), retrievedReview.getReviewerName());
        assertEquals(review.getReview(), retrievedReview.getReview());
    }

    @Test
    public void shouldDeleteReview() {
        Review existingReview = reviewRepository.findById(review.getId()).orElse(null);
        assertNotNull(existingReview);

        reviewRepository.delete(review);
        Review deletedReview = reviewRepository.findById(review.getId()).orElse(null);
        assertNull(deletedReview);
    }

    @Test
    public void shouldCreateReview() {
        List<Review> reviews = reviewRepository.findAll();
        assertNotNull(reviews);
        assertEquals(2, reviews.size());

        Review newReview = new Review();
        newReview.setGameId(4);
        newReview.setReviewerId(8L);
        newReview.setDate(reviewDate);
        newReview.setRating(3);
        newReview.setReviewerName("Risto Stoikov");
        reviewRepository.save(newReview);

        reviews = reviewRepository.findAll();
        assertNotNull(reviews);
        assertEquals(3, reviews.size());
    }

    @Test
    public void shouldUpdateReview() {
        assertNotEquals("Updated review", review.getReview());
        review.setReview("Updated review");
        reviewRepository.save(review);

        Review updatedReview = reviewRepository.findById(review.getId()).orElse((null));
        assertNotNull(updatedReview);
        assertEquals("Updated review", updatedReview.getReview());
    }
}
