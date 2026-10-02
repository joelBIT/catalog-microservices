package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.domain.Review;
import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.exceptions.NotFoundException;
import eu.joel_rollny.review_service.mappers.ReviewMapper;
import eu.joel_rollny.review_service.repositories.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private static final Logger logger = LoggerFactory.getLogger(ReviewServiceImpl.class);

    public ReviewServiceImpl(ReviewRepository reviewRepository, ReviewMapper reviewMapper) {
        this.reviewRepository = reviewRepository;
        this.reviewMapper = reviewMapper;
    }

    @Override
    public ReviewDTO addReview(CreateReviewDTO review) {
        logger.info("Creating review for game with id: {} by user with id: {}", review.gameId(), review.reviewerId());
        Review createdReview = reviewRepository.save(reviewMapper.map(review));
        logger.info("Created review for game with id: {} by user with id: {}", review.gameId(), review.reviewerId());
        return reviewMapper.map(createdReview);
    }

    @Override
    public ReviewDTO updateReview(ReviewDTO review) {
        logger.info("Updating review for game with id: {} by user with id: {}", review.gameId(), review.reviewerId());

        if (!reviewRepository.existsById(review.id())) {
            logger.warn("Review with id {} not found when trying to update review", review.id());
            throw new NotFoundException("Review with id " + review.id() + " not found");
        }
        Review updatedReview = reviewRepository.save(reviewMapper.map(review));

        logger.info("Updated review for game with id: {} by user with id: {}", review.gameId(), review.reviewerId());
        return reviewMapper.map(updatedReview);
    }

    @Override
    public void deleteReview(long reviewId) {
        logger.info("Deleting review with id: {}", reviewId);
        reviewRepository.deleteById(reviewId);
        logger.info("Deleted review with id: {}", reviewId);
    }

    @Override
    public ReviewDTO getReviewById(long reviewId) {
        logger.info("Fetching review with id: {}", reviewId);

        ReviewDTO review = reviewRepository.findById(reviewId)
                .map(reviewMapper::map)
                .orElseThrow(() -> {
                    logger.error("Review not found with id: {}", reviewId);
                    return new NotFoundException("No review found for review id " + reviewId);
                });

        logger.info("Successfully fetched review with id: {}", reviewId);
        return review;
    }

    @Override
    public ReviewListDTO getAllReviews(int pageNumber, int pageSize) {
        logger.info("Trying to fetch all reviews with pageNumber: {} and pageSize: {}", pageNumber, pageSize);

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Set<ReviewDTO> reviews = reviewRepository.findAll(pageable)
                .stream()
                .map(reviewMapper::map)
                .collect(Collectors.toSet());

        logger.info("Successfully fetched all reviews for pageNumber: {} and pageSize: {}", pageNumber, pageSize);
        return new ReviewListDTO(pageNumber, pageSize, reviews);
    }

    @Override
    public ReviewListDTO getReviewsForUser(long userId, int pageNumber, int pageSize) {
        logger.info("Trying to fetch all reviews for user with id: {}", userId);

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Set<ReviewDTO> reviews = reviewRepository.findAllByReviewerId(userId, pageable)
                .stream()
                .map(reviewMapper::map)
                .collect(Collectors.toSet());

        logger.info("Successfully fetched all reviews for user with id: {}", userId);
        return new ReviewListDTO(pageNumber, pageSize, reviews);
    }

    @Override
    public ReviewListDTO getReviewsForGame(int gameId, int pageNumber, int pageSize) {
        logger.info("Trying to fetch all reviews for game with id {} and page number {} and page size {}", gameId, pageNumber, pageSize);

        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Set<ReviewDTO> reviews = reviewRepository.findAllByGameId(gameId, pageable)
                .stream()
                .map(reviewMapper::map)
                .collect(Collectors.toSet());

        logger.info("Successfully fetched all reviews for game with id {} and page number {} and page size {}", gameId, pageNumber, pageSize);
        return new ReviewListDTO(pageNumber, pageSize, reviews);
    }
}
