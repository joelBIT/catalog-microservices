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

import static eu.joel_rollny.auth_service.utils.AuthUtils.*;

/**
 * Propagation.MANDATORY: refuses to run outside a transaction, which would silently reintroduce the lost-event problem.
 */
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

    @Transactional(propagation = Propagation.MANDATORY)
    public void userCreated(User user) {
        UserCreatedData data = new UserCreatedData(user.getId(), user.getEmail(), user.getUsername(), List.copyOf(user.getRoles()));
        write(USER_CREATED_EVENT, String.valueOf(user.getId()), data);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void emailUpdated(User user) {
        write(EMAIL_UPDATED_EVENT, String.valueOf(user.getId()), new EmailUpdatedData(user.getId(), user.getEmail()));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void usernameUpdated(User user) {
        write(USERNAME_UPDATED_EVENT, String.valueOf(user.getId()), new UsernameUpdatedData(user.getId(), user.getUsername()));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void rolesChanged(User user) {
        List<String> roles = user.getRoles().stream().sorted().toList(); // stable order, easy to compare
        write(ROLES_CHANGED_EVENT, String.valueOf(user.getId()), new RolesChangedData(user.getId(), roles));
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