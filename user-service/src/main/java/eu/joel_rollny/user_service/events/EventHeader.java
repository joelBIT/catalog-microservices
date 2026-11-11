package eu.joel_rollny.user_service.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Only the envelope fields that are the same for every event.
 * The listener parses this first to learn the type, and ignores data because it doesn’t yet know what shape it has.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EventHeader(String eventId, String type, int version) { }