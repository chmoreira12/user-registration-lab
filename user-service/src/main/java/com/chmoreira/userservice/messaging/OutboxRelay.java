package com.chmoreira.userservice.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "lab.messaging", matchIfMissing = true)
public class OutboxRelay {
    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private final RegistrationOutbox outbox;
    private final RegistrationPublisher publisher;

    public OutboxRelay(RegistrationOutbox outbox, RegistrationPublisher publisher) {
        this.outbox = outbox;
        this.publisher = publisher;
    }

    @Scheduled(fixedDelayString = "${lab.interval:2000}")
    public void flush() {
        for (var event : outbox.pending()) {
            try (var ignored = org.slf4j.MDC.putCloseable("correlationId", event.correlationId())) {
                publisher.publish(event);
                outbox.markPublished(event.eventId());
                log.info("Evento {} publicado", event.eventId());
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception error) {
                log.warn("Evento {} continua pendente ({})", event.eventId(), error.getClass().getSimpleName());
                return;
            }
        }
    }
}
