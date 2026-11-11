package eu.joel_rollny.user_service.events;

import eu.joel_rollny.user_service.services.UserProvisioningService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class UserEventsListener {
    private static final Logger logger = LoggerFactory.getLogger(UserEventsListener.class);
    private final JsonMapper jsonMapper;
    private final UserProvisioningService provisioningService;

    public UserEventsListener(JsonMapper jsonMapper, UserProvisioningService provisioningService) {
        this.jsonMapper = jsonMapper;
        this.provisioningService = provisioningService;
    }

    @KafkaListener(topics = "${events.user-topic}")
    public void onMessage(String payload) {
        EventHeader header = parse(payload, EventHeader.class);

        switch (header.type()) {
            case "USER_CREATED" -> provisioningService.createUser(parse(payload, UserCreatedEvent.class).data());
            default -> logger.debug("Ignoring event type {}", header.type()); // newer producers may add types
        }
    }

    private <T> T parse(String payload, Class<T> type) {
        try {
            return jsonMapper.readValue(payload, type);
        } catch (Exception e) {
            // Retrying a malformed message never helps; the error handler sends IllegalArgumentException straight to the DLT.
            throw new IllegalArgumentException("Malformed event", e);
        }
    }
}
