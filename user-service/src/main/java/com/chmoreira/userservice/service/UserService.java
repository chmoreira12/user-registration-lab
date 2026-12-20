package com.chmoreira.userservice.service;

import com.chmoreira.userservice.dto.RegisterRequest;
import com.chmoreira.userservice.dto.UserResponse;
import com.chmoreira.userservice.entity.User;
import com.chmoreira.userservice.messaging.RegistrationOutbox;
import com.chmoreira.userservice.exception.DuplicateEmailException;
import com.chmoreira.userservice.exception.UserNotFoundException;
import com.chmoreira.userservice.mapper.UserMapper;
import com.chmoreira.userservice.repository.UserRepository;
import com.chmoreira.userservice.security.Credentials;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    private final RegistrationOutbox outbox;

    public UserService(UserRepository users, PasswordEncoder encoder, RegistrationOutbox outbox) {
        this.outbox = outbox;
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        Credentials.checkPassword(request.password());
        String email = Credentials.email(request.email());
        if (users.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException();
        }
        User user = new User(request.name().strip(), email, encoder.encode(request.password()));
        User saved = users.saveAndFlush(user);
        outbox.enqueue(saved);
        return UserMapper.toResponse(saved);
    }

    @Cacheable(cacheNames = "profiles", key = "#id")
    @Transactional(readOnly = true)
    public UserResponse profile(Long id) {
        return UserMapper.toResponse(find(id));
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(UserNotFoundException::new);
    }

    @CacheEvict(cacheNames = "profiles", key = "#id")
    @Transactional
    public UserResponse rename(Long id, String name) {
        User user = find(id);
        user.rename(name.strip());
        // O Hibernate detecta a mudança na entidade gerenciada ao concluir a transação.
        return UserMapper.toResponse(user);
    }
}
