package com.chmoreira.notifications;

import org.apache.kafka.common.TopicPartition;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class RecoveryConfig {
    @Bean
    DefaultErrorHandler retry(KafkaTemplate<String, String> template, RegistrationListener listener,
                              NotificationService notifications) {
        var dlt = new DeadLetterPublishingRecoverer(template,
                (record, error) -> new TopicPartition("user.registered.DLT", record.partition()));
        dlt.setFailIfSendResultIsError(true);
        var handler = new DefaultErrorHandler((record, failure) -> {
            dlt.accept(record, failure);
            UserRegistered event;
            try {
                event = listener.parse((String) record.value());
            } catch (IllegalArgumentException malformed) {
                LoggerFactory.getLogger(RecoveryConfig.class).warn("Evento inválido isolado na DLT");
                return;
            }
            notifications.failed(event);
        }, new FixedBackOff(1000, 2));
        handler.addNotRetryableExceptions(IllegalArgumentException.class);
        return handler;
    }
}
