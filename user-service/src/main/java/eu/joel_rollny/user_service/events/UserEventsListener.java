package eu.joel_rollny.user_service.events;

import eu.joel_rollny.user_service.services.UserProvisioningService;
import eu.joel_rollny.user_service.services.UserSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import static eu.joel_rollny.user_service.utils.ServiceUtils.*;

@Component
public class UserEventsListener {
    private static final Logger logger = LoggerFactory.getLogger(UserEventsListener.class);
    private final JsonMapper jsonMapper;
    private final UserProvisioningService provisioningService;
    private final UserSyncService syncService;

    public UserEventsListener(JsonMapper jsonMapper, UserProvisioningService provisioningService, UserSyncService userSyncService) {
        this.jsonMapper = jsonMapper;
        this.provisioningService = provisioningService;
        this.syncService = userSyncService;
    }

    /**
     * Spring Kafka calls this for every message on the topic.
     * By default, Spring Kafka commits the offset after the listener method returns without an exception.
     * If an exception is thrown (for example the database is briefly down), the error handler retries 3 times,
     * one second apart, and then sends the message to the dead-letter topic and moves on,
     * so one bad message never blocks the partition.
     */
    @KafkaListener(topics = "${events.user-topic}")
    public void onMessage(String payload) {
        EventHeader header = parse(payload, EventHeader.class);

        switch (header.type()) {
            case USER_CREATED_EVENT -> provisioningService.createUser(parse(payload, UserCreatedEvent.class).data());
            case EMAIL_UPDATED_EVENT -> syncService.updateEmail(parse(payload, EmailUpdatedEvent.class).data());
            case USERNAME_UPDATED_EVENT -> syncService.updateUsername(parse(payload, UsernameUpdatedEvent.class).data());
            case ROLES_CHANGED_EVENT -> syncService.updateRoles(parse(payload, RolesChangedEvent.class).data());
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
