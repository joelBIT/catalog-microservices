package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.domain.Review;
import eu.joel_rollny.review_service.dto.CreateReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewDTO;
import eu.joel_rollny.review_service.dto.ReviewListDTO;
import eu.joel_rollny.review_service.dto.UpdateReviewDTO;
import eu.joel_rollny.review_service.exceptions.DuplicateException;
import eu.joel_rollny.review_service.exceptions.NotFoundException;
import eu.joel_rollny.review_service.exceptions.UserMismatchException;
import eu.joel_rollny.review_service.mappers.ReviewMapper;
import eu.joel_rollny.review_service.repositories.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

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
    public ReviewDTO addReview(CreateReviewDTO review, long userId, String reviewerName) {
        if (reviewRepository.existsByReviewerIdAndGameId(userId, review.gameId())) {
            throw new DuplicateException("You have already reviewed this game");
        }

        Review mappedReview = reviewMapper.map(review);
        mappedReview.setReviewerId(userId);
        mappedReview.setReviewerName(reviewerName);
        Review createdReview = reviewRepository.saveAndFlush(mappedReview);     // a race on the unique constraint fails here

        logger.info("Created review for game with id: {} by user with id: {}", review.gameId(), userId);
        return reviewMapper.map(createdReview);
    }

    @Override
    public ReviewDTO updateReview(UpdateReviewDTO review, long userId) {
        Review foundReview = reviewRepository.findById(review.id())
                .orElseThrow(() -> {
                    logger.error("Review with id {} not found", review.id());
                    return new NotFoundException("No review found for review id " + review.id());
                });

        if (foundReview.getReviewerId() != userId) {
            throw new UserMismatchException("A user can only update their own reviews");
        }

        foundReview.setReview(review.review());
        foundReview.setHeading(review.heading());
        foundReview.setRating(review.rating());
        Review updatedReview = reviewRepository.save(foundReview);

        logger.info("Updated review for game with id: {} by user with id: {}", foundReview.getGameId(), foundReview.getReviewerId());
        return reviewMapper.map(updatedReview);
    }

    @Override
    public void deleteReview(long reviewId, long userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> {
                    logger.error("Review with id {} not found", reviewId);
                    return new NotFoundException("No review found for review id " + reviewId);
                });

        if (review.getReviewerId() != userId) {
            throw new UserMismatchException("A user can only delete their own reviews");
        }

        reviewRepository.delete(review);
        logger.info("Deleted review with id: {}", reviewId);
    }

    @Override
    public ReviewDTO getReviewById(long reviewId) {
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
        Page<Review> page = reviewRepository.findAll(PageRequest.of(pageNumber, pageSize, Sort.by("id")));

        logger.info("Successfully fetched all reviews for pageNumber: {} and pageSize: {}", pageNumber, pageSize);
        return new ReviewListDTO(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getContent().stream().map(reviewMapper::map).toList());
    }

    @Override
    public ReviewListDTO getReviewsForUser(long userId, int pageNumber, int pageSize) {
        Page<Review> page = reviewRepository.findAllByReviewerId(userId, PageRequest.of(pageNumber, pageSize, Sort.by("id")));

        logger.info("Successfully fetched all reviews for user with id: {}", userId);
        return new ReviewListDTO(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getContent().stream().map(reviewMapper::map).toList());
    }

    @Override
    public ReviewListDTO getReviewsForGame(int gameId, int pageNumber, int pageSize) {
        Page<Review> page = reviewRepository.findAllByGameId(gameId, PageRequest.of(pageNumber, pageSize, Sort.by("id")));

        logger.info("Successfully fetched all reviews for game with id {} and page number {} and page size {}", gameId, pageNumber, pageSize);
        return new ReviewListDTO(
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getContent().stream().map(reviewMapper::map).toList());
    }
}
