package com.chmoreira.userservice;

import com.chmoreira.userservice.dto.RegisterRequest;
import com.chmoreira.userservice.entity.User;
import com.chmoreira.userservice.exception.DuplicateEmailException;
import com.chmoreira.userservice.exception.UserNotFoundException;
import com.chmoreira.userservice.repository.UserRepository;
import com.chmoreira.userservice.service.UserService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository users;
    @Mock com.chmoreira.userservice.messaging.RegistrationOutbox outbox;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;

    private final RegisterRequest request = new RegisterRequest(" Ana ", "ANA@example.com", "senha-local");

    @Test
    void storesOnlyEncodedPassword() {
        when(encoder.encode(request.password())).thenReturn("hash");
        when(users.saveAndFlush(any(User.class))).thenAnswer(call -> call.getArgument(0));

        var response = service.register(request);

        var stored = ArgumentCaptor.forClass(User.class);
        verify(users).saveAndFlush(stored.capture());
        verify(outbox).enqueue(stored.getValue());
        assertEquals("hash", stored.getValue().getPasswordHash());
        assertEquals("ana@example.com", response.email());
        assertEquals("Ana", response.name());
    }

    @Test
    void avoidsWritingDuplicates() {
        when(users.findByEmail("ana@example.com"))
                .thenReturn(Optional.of(new User("Ana", "ana@example.com", "hash")));
        assertThrows(DuplicateEmailException.class, () -> service.register(request));
        verifyNoInteractions(encoder);
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void reportsMissingProfile() {
        assertThrows(UserNotFoundException.class, () -> service.profile(8L));
    }

    @Test
    void changesOnlyName() {
        var account = new User("Ana", "ana@example.com", "hash");
        when(users.findById(1L)).thenReturn(Optional.of(account));
        var response = service.rename(1L, " Lia ");
        assertEquals("Lia", response.name());
        assertEquals("ana@example.com", response.email());
    }
}
