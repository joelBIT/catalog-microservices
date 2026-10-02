package eu.joel_rollny.review_service.repositories;

import eu.joel_rollny.review_service.domain.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findAllByReviewerId(long reviewerId, Pageable pageable);
    Page<Review> findAllByGameId(int gameId, Pageable pageable);
}
