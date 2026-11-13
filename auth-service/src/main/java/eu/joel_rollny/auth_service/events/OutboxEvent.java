package eu.joel_rollny.auth_service.events;

import jakarta.persistence.*;

import java.time.Instant;

/**
 * A JPA entity for the OUTBOX_EVENTS table, which holds events waiting to be published.
 *
 * id               is the event id as a String, the same value as eventId inside the payload, so a row and its message can be matched.
 * topic            is where to publish.
 * eventKey         is the Kafka message key, here the user id. Kafka sends messages with the same key to the same partition, and a partition is ordered. That is why USER_CREATED can’t overtake a later EMAIL_UPDATED for the same user. The column is named event_key because key is a reserved word in SQL.
 * eventType        is kept as plain text for debugging and queries.
 * payload          is the complete envelope as a JSON string (up to 4000 characters, which is plenty for small events).
 * createdAt        is set once in the constructor. sentAt is null until the relay publishes the row, so “unsent” means “sent_at is null”.
 *
 * The index on (sent_at, created_at) makes the relay’s query (“unsent, oldest first”) cheap even when the table holds a lot of old sent rows.
 */
@Entity
@Table(name = "OUTBOX_EVENTS", indexes = @Index(columnList = "sent_at, created_at"))
public class OutboxEvent {

    protected OutboxEvent() {}

    public OutboxEvent(String id, String topic, String eventKey, String eventType, String payload) {
        this.id = id;
        this.topic = topic;
        this.eventKey = eventKey;
        this.eventType = eventType;
        this.payload = payload;
        this.createdAt = Instant.now();
    }

    @Id
    private String id;                      // the eventId

    @Column(nullable = false)
    private String topic;

    @Column(name = "event_key", nullable = false)
    private String eventKey;                // the Kafka message key (the user id), keeps one user's events in order

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(nullable = false, length = 4000)
    private String payload;                 // the whole envelope as JSON

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    public String getId() { return id; }
    public String getTopic() { return topic; }
    public String getEventKey() { return eventKey; }
    public String getEventType() { return eventType; }
    public String getPayload() { return payload; }
}
