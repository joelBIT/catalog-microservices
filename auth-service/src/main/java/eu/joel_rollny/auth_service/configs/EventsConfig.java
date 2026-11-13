package eu.joel_rollny.auth_service.configs;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class EventsConfig {

    @Bean
    NewTopic userEventsTopic(@Value("${events.user-topic}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build(); // replicas(1) is for the single dev broker
    }
}