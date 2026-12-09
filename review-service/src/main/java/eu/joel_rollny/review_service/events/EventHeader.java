package eu.joel_rollny.review_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EventHeader(String eventId, String type, int version) { }