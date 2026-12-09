package eu.joel_rollny.review_service.events;

import eu.joel_rollny.review_service.services.ReviewerNameSyncService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import static eu.joel_rollny.review_service.utils.ReviewUtils.USERNAME_UPDATED_EVENT;

@Component
public class UserEventsListener {
    private final JsonMapper jsonMapper;
    private final ReviewerNameSyncService syncService;

    public UserEventsListener(JsonMapper jsonMapper, ReviewerNameSyncService syncService) {
        this.jsonMapper = jsonMapper;
        this.syncService = syncService;
    }

    @KafkaListener(topics = "${events.user-topic}")
    public void onMessage(String payload) {
        EventHeader header = parse(payload, EventHeader.class);
        if (USERNAME_UPDATED_EVENT.equals(header.type())) {
            syncService.updateReviewerName(parse(payload, UsernameUpdatedEvent.class).data());
        }
        // every other event type is irrelevant to reviews
    }

    private <T> T parse(String payload, Class<T> type) {
        try {
            return jsonMapper.readValue(payload, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("Malformed event", e); // not retried, goes straight to the DLT
        }
    }
}