package com.chmoreira.userservice;

import com.chmoreira.userservice.messaging.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;

class OutboxRelayTest {
    @Test
    void marksOnlyAfterSuccess() throws Exception {
        var outbox = mock(RegistrationOutbox.class);
        var publisher = mock(RegistrationPublisher.class);
        var relay = new OutboxRelay(outbox, publisher);
        var event = new UserRegistered(UUID.randomUUID(), 1, "Ana", Instant.now());
        when(outbox.pending()).thenReturn(List.of(event));
        doThrow(new IllegalStateException()).doNothing().when(publisher).publish(event);
        relay.flush();
        verify(outbox, never()).markPublished(any());
        relay.flush();
        verify(publisher, times(2)).publish(event);
        verify(outbox).markPublished(event.eventId());
    }
}
