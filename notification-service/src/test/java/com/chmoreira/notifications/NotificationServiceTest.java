package com.chmoreira.notifications;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {
    @Test
    void absenceMeansPending() {
        var repository = mock(NotificationRepository.class);
        when(repository.findByUserId(7L)).thenReturn(Optional.empty());
        var view = new NotificationService(repository).current(7L);
        assertEquals(Notification.Status.PENDING, view.status());
        assertNull(view.createdAt());
        verify(repository).findByUserId(7L);
    }
}
