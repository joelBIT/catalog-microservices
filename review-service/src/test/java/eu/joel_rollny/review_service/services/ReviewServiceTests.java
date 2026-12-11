package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.domain.Review;
import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.dto.UpdateReviewDTO;
import eu.joel_rollny.review_service.exceptions.DuplicateException;
import eu.joel_rollny.review_service.exceptions.GlobalExceptionHandler;
import eu.joel_rollny.review_service.mappers.ReviewMapper;
import eu.joel_rollny.review_service.repositories.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReviewServiceTests {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private final ReviewMapper reviewMapper = new ReviewMapper();
    private final LocalDate reviewDate = LocalDate.now();
    private final Review review = new Review();
    private UpdateReviewDTO updateReviewDTO;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewServiceImpl(reviewRepository, reviewMapper);

        review.setId(3L);
        review.setGameId(5);
        review.setHeading("Turtles");
        review.setReview("Some old game");
        review.setReviewerName("Karl Kurtz");
        review.setReviewerId(67L);
        review.setRating(5);
        review.setDate(reviewDate);

        updateReviewDTO = new UpdateReviewDTO(3L, "Mega Man rules x5", "Mega Man", 5);
    }

    @Test
    public void shouldGetReviewDTOById() {
        when(reviewRepository.findById(review.getId())).thenReturn(Optional.of(review));

        ReviewDTO result = reviewService.getReviewById(review.getId());

        assertEquals(review.getId(), result.id());
        assertEquals(review.getRating(), result.rating());
        assertEquals(review.getGameId(), result.gameId());
        assertEquals(review.getReviewerId(), result.reviewerId());
        verify(reviewRepository, times(1)).findById(review.getId());
    }

    @Test
    public void shouldReturnAllReviewsByGameForPageAndSize() {
        Page<Review> page = mock(Page.class);
        when(reviewRepository.findAllByGameId(eq(review.getGameId()), any(PageRequest.class))).thenReturn(page);

        ReviewListDTO result = reviewService.getReviewsForGame(review.getGameId(), 1, 5);

        assertNotNull(result);
        verify(reviewRepository, times(1)).findAllByGameId(eq(review.getGameId()), any(Pageable.class));
    }

    @Test
    public void shouldReturnAllReviewsByUserForPageAndSize() {
        Page<Review> page = mock(Page.class);
        when(reviewRepository.findAllByReviewerId(eq(review.getReviewerId()), any(PageRequest.class))).thenReturn(page);

        ReviewListDTO result = reviewService.getReviewsForUser(review.getReviewerId(), 1, 5);

        assertNotNull(result);
        verify(reviewRepository, times(1)).findAllByReviewerId(eq(review.getReviewerId()), any(Pageable.class));
    }

    @Test
    public void shouldReturnAllReviewsForPageAndSize() {
        Page<Review> page = mock(Page.class);
        when(reviewRepository.findAll(any(PageRequest.class))).thenReturn(page);

        ReviewListDTO result = reviewService.getAllReviews( 1, 5);

        assertNotNull(result);
        verify(reviewRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    public void shouldReturnCreatedReview() {
        when(reviewRepository.saveAndFlush(any(Review.class))).thenReturn(review);

        CreateReviewDTO reviewDTO = new CreateReviewDTO( "Mega Man rules x5", "Mega Man", 5,  5);
        ReviewDTO result = reviewService.addReview(reviewDTO, 3L, "Karl Kurtz");

        assertNotNull(result);
        verify(reviewRepository, times(1)).saveAndFlush(any(Review.class));
    }

    @Test
    public void shouldRejectSecondReviewOfTheSameGame() {
        when(reviewRepository.existsByReviewerIdAndGameId(3L, 5)).thenReturn(true);

        assertThrows(DuplicateException.class,
                () -> reviewService.addReview(new CreateReviewDTO("x", "y", 5, 5), 3L, "Karl Kurtz"));

        verify(reviewRepository, never()).saveAndFlush(any());
    }

    @Test
    void validationErrorsBecomeAProblemDetailWithAnErrorsMap() throws Exception {
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(new Object(), "dto");
        result.addError(new FieldError("dto", "rating", "must be greater than 0"));
        result.addError(new FieldError("dto", "rating", "must be less than or equal to 5"));
        result.addError(new FieldError("dto", "heading", "must not be blank"));
        MethodParameter parameter = new MethodParameter(Object.class.getMethod("equals", Object.class), 0);

        ProblemDetail problem = new GlobalExceptionHandler()
                .handleMethodArgumentNotValidException(new MethodArgumentNotValidException(parameter, result));

        assertEquals(400, problem.getStatus());
        assertEquals("Invalid request body", problem.getDetail());
        Map<?, ?> errors = (Map<?, ?>) problem.getProperties().get("errors");
        assertEquals("must be greater than 0; must be less than or equal to 5", errors.get("rating"));
        assertEquals("must not be blank", errors.get("heading"));
    }

    @Test
    public void shouldReturnUpdatedReview() {
        when(reviewRepository.save(any(Review.class))).thenReturn(review);
        when(reviewRepository.findById(eq(review.getId()))).thenReturn(Optional.of(review));

        ReviewDTO reviewDTO = new ReviewDTO(3L, "Mega Man rules x5", "Mega Man", 5, 67L, "Karl Kurtz", 5, reviewDate);
        ReviewDTO result = reviewService.updateReview(updateReviewDTO, reviewDTO.reviewerId());

        assertNotNull(result);
        verify(reviewRepository, times(1)).save(any(Review.class));
    }

    @Test
    public void shouldDeleteReview() {
        when(reviewRepository.findById(eq(review.getId()))).thenReturn(Optional.of(review));
        reviewService.deleteReview(review.getId(), review.getReviewerId());

        verify(reviewRepository, times(1)).delete(eq(review));
    }
}
