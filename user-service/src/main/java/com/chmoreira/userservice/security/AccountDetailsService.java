package com.chmoreira.userservice.security;

import com.chmoreira.userservice.repository.UserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class AccountDetailsService implements UserDetailsService {
    private final UserRepository users;

    public AccountDetailsService(UserRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        var account = users.findByEmail(Credentials.email(email))
                .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
        // A busca usa e-mail, mas a identidade autenticada é o ID estável.
        return User.withUsername(account.getId().toString())
                .password(account.getPasswordHash())
                .roles("USER")
                .build();
    }
}
