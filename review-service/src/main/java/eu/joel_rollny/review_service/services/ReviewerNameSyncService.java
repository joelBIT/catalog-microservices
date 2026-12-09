package eu.joel_rollny.review_service.services;

import eu.joel_rollny.review_service.events.UsernameUpdatedEvent;
import eu.joel_rollny.review_service.repositories.ReviewRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewerNameSyncService {
    private static final Logger logger = LoggerFactory.getLogger(ReviewerNameSyncService.class);
    private final ReviewRepository reviewRepository;

    public ReviewerNameSyncService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    /** Idempotent: applying the same event twice sets the same name twice. */
    @Transactional
    public void updateReviewerName(UsernameUpdatedEvent.UsernameUpdatedData data) {
        int updated = reviewRepository.updateReviewerName(data.userId(), data.username());
        logger.info("Updated reviewer name on {} review(s) for auth user {}", updated, data.userId());
    }
}