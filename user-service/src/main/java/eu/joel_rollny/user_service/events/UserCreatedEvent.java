package eu.joel_rollny.user_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * The full shape of a USER_CREATED message, including the nested UserCreatedData.
 * It’s a copy of the producer’s classes on purpose, so the two services don’t share code and can be deployed
 * separately. @JsonIgnoreProperties(ignoreUnknown = true) makes this a tolerant reader: if auth-service adds a
 * field later, user-service doesn’t break. The fields it doesn’t declare (like occurredAt) are skipped.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record UserCreatedEvent(String eventId, String type, int version, UserCreatedData data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserCreatedData(long userId, String email, String username, List<String> roles) { }
}