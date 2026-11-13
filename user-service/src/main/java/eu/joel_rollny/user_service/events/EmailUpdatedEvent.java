package eu.joel_rollny.user_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EmailUpdatedEvent(String eventId, String type, int version, EmailUpdatedData data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EmailUpdatedData(long userId, String email) { }
}