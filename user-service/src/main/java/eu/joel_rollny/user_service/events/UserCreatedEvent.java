package eu.joel_rollny.user_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserCreatedEvent(String eventId, String type, int version, UserCreatedData data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserCreatedData(long userId, String email, String username, List<String> roles) { }
}