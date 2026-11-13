package eu.joel_rollny.auth_service.events;

import eu.joel_rollny.auth_service.domain.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class OutboxWriter {
    private final OutboxEventRepository repository;
    private final JsonMapper jsonMapper;
    private final String userTopic;

    public OutboxWriter(OutboxEventRepository repository, JsonMapper jsonMapper, @Value("${events.user-topic}") String userTopic) {
        this.repository = repository;
        this.jsonMapper = jsonMapper;
        this.userTopic = userTopic;
    }

    /**
     * MANDATORY: refuses to run outside a transaction, which would silently reintroduce the lost-event problem.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void userCreated(User user) {
        UserCreatedData data = new UserCreatedData(user.getId(), user.getEmail(), user.getUsername(), List.copyOf(user.getRoles()));
        write("USER_CREATED", String.valueOf(user.getId()), data);
    }

    private void write(String type, String key, Object data) {
        String eventId = UUID.randomUUID().toString();
        EventEnvelope<Object> envelope = new EventEnvelope<>(eventId, type, 1, Instant.now().toString(), data);
        String payload;
        try {
            payload = jsonMapper.writeValueAsString(envelope);
        } catch (Exception e) {
            throw new IllegalStateException("Could not serialize " + type + " event", e);
        }
        repository.save(new OutboxEvent(eventId, userTopic, key, type, payload));
    }
}