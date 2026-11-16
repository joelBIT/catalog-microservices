package eu.joel_rollny.user_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RolesChangedEvent(String eventId, String type, int version, RolesChangedData data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RolesChangedData(long userId, List<String> roles) { }
}