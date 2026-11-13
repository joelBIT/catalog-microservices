package eu.joel_rollny.auth_service.events;

/**
 * Every message on the topic has this outer shape, whatever the event.
 * That lets a consumer read type first and decide what to do before it knows what data looks like.
 *
 * @param eventId       is a unique id, and consumers can use it to recognize duplicates.
 * @param type          is a string such as USER_CREATED.
 * @param version       lets you change data in the future without breaking consumers (v2 events can be handled separately).
 * @param occurredAt    is an ISO-8601 timestamp stored as a String, which avoids depending on how a JSON library formats date objects.
 * @param data          makes the record generic, so one wrapper works for every event type.
 */
public record EventEnvelope<T>(String eventId, String type, int version, String occurredAt, T data) { }
