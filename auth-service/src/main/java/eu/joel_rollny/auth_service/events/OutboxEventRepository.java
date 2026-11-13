package eu.joel_rollny.auth_service.events;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, String> {

    /**
     * is a derived query: unsent rows, oldest first, at most 50 per run. The limit keeps one run short, and the
     * ordering preserves publish order.
     */
    List<OutboxEvent> findTop50BySentAtIsNullOrderByCreatedAtAsc();

    /**
     * is an UPDATE query that sets only sentAt by id. It avoids loading and re-saving the whole entity. @Modifying
     * marks it as a write query, and @Transactional is there because the relay method itself isn’t transactional, so
     * each update gets its own small transaction. A failure on event 5 can’t undo the marks for events 1 to 4.
     */
    @Transactional
    @Modifying
    @Query("update OutboxEvent e set e.sentAt = :now where e.id = :id")
    int markSent(@Param("id") String id, @Param("now") Instant now);

    /**
     * is for cleanup. It returns how many rows it deleted. A derived delete loads the rows first, which is fine at
     * this scale. If the table gets large, a bulk @Query("delete ...") is cheaper.
     */
    @Transactional
    long deleteBySentAtBefore(Instant cutoff);
}