package eu.joel_rollny.user_service.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {

    /**
     * Boot applies this handler to the listener container automatically.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
        // After 3 retries (1 s apart) the message goes to <topic>.DLT instead of blocking the partition.
        DefaultErrorHandler handler = new DefaultErrorHandler(new DeadLetterPublishingRecoverer(template), new FixedBackOff(1000L, 3L));
        handler.addNotRetryableExceptions(IllegalArgumentException.class); // malformed: straight to the DLT
        return handler;
    }

    /**
     * The dead-letter topic needs at least as many partitions as the source topic.
     */
    @Bean
    NewTopic userEventsDeadLetterTopic(@Value("${events.user-topic}") String name) {
        return TopicBuilder.name(name + ".DLT").partitions(3).replicas(1).build();
    }
}
