package eu.joel_rollny.review_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsernameUpdatedEvent(String eventId, String type, int version, UsernameUpdatedData data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UsernameUpdatedData(long userId, String username) { }
}