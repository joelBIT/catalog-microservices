package eu.joel_rollny.review_service.repositories;

import eu.joel_rollny.review_service.domain.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findAllByReviewerId(long reviewerId);
    Page<Review> findAllByGameId(int gameId, Pageable pageable);
}
