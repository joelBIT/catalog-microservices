package eu.joel_rollny.auth_service.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * The part that talks to Kafka.
 */
@Component
public class OutboxRelay {
    private static final Logger logger = LoggerFactory.getLogger(OutboxRelay.class);
    private final OutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxRelay(OutboxEventRepository repository, KafkaTemplate<String, String> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * kafkaTemplate.send(topic, key, payload) returns a future, and .get(5, TimeUnit.SECONDS) waits for the broker’s
     * acknowledgement. With acks=all that means the message is safely stored. Blocking here is deliberate, because the
     * row must only be marked sent once Kafka confirmed it.
     *
     * If the app crashes after Kafka acknowledged a message but before markSent, the next run sends it again. Duplicates
     * are possible, and losses aren’t. This is why the consumer in user-service checks existsByUserId.
     *
     * One limitation to know about: if a single row can never be sent (for example it exceeds Kafka’s maximum message
     * size), the relay retries it forever and everything behind it waits. For now you’d notice it in the warnings. Later
     * you could add an attempts counter and skip or park rows after N failures.
     */
    @Scheduled(fixedDelayString = "${events.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        List<OutboxEvent> pending = repository.findTop50BySentAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent event : pending) {
            try {
                kafkaTemplate.send(event.getTopic(), event.getEventKey(), event.getPayload())
                        .get(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException e) {
                // Stop here so later events are not sent ahead of this one. Retried on the next tick.
                // If the ack was lost, the event may be sent twice. Consumers are idempotent.
                logger.warn("Could not publish {} event {}: {}", event.getEventType(), event.getId(), e.toString());
                return;
            }
            repository.markSent(event.getId(), Instant.now());
        }
    }

    /**
     * purgeOldSentEvents runs daily at 03:00 (server time zone) and deletes rows that were sent more than 7 days ago, so
     * the table doesn’t grow forever. The week gives you time to look at recent events if something went wrong.
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void purgeOldSentEvents() {
        long removed = repository.deleteBySentAtBefore(Instant.now().minus(Duration.ofDays(7)));
        logger.info("Purged {} sent outbox events", removed);
    }
}
