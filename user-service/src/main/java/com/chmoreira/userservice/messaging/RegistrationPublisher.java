package com.chmoreira.userservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class RegistrationPublisher {
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper json;

    public RegistrationPublisher(KafkaTemplate<String, String> kafka, ObjectMapper json) {
        this.kafka = kafka;
        this.json = json;
    }

    public void publish(UserRegistered event) throws Exception {
        kafka.send("user.registered", Long.toString(event.userId()), json.writeValueAsString(event))
                .get(8, TimeUnit.SECONDS);
    }
}
