package com.chmoreira.notifications;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class Topics {
    @Bean
    NewTopic registered() {
        return TopicBuilder.name("user.registered").partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic deadLetters() {
        return TopicBuilder.name("user.registered.DLT").partitions(3).replicas(1).build();
    }
}
