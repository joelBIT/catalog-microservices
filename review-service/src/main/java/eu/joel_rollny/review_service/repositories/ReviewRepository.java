package eu.joel_rollny.review_service.repositories;

import eu.joel_rollny.review_service.domain.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    Page<Review> findAllByReviewerId(long reviewerId, Pageable pageable);
    Page<Review> findAllByGameId(int gameId, Pageable pageable);
    boolean existsByReviewerIdAndGameId(long reviewerId, int gameId);

    @Modifying
    @Query("update Review r set r.reviewerName = :name where r.reviewerId = :userId")
    int updateReviewerName(@Param("userId") long userId, @Param("name") String name);
}
