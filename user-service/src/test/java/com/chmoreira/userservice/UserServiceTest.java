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
        assertEquals("hash", stored.getValue().getPasswordHash());
        assertEquals("ana@example.com", response.email());
        assertEquals("Ana", response.name());
    }
}
