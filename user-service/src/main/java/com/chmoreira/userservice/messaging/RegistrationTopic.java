package com.chmoreira.userservice.messaging;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@org.springframework.scheduling.annotation.EnableScheduling
@ConditionalOnProperty(name = "lab.messaging", matchIfMissing = true)
public class RegistrationTopic {
    @Bean
    NewTopic registered() {
        return TopicBuilder.name("user.registered").partitions(3).replicas(1).build();
    }
}
