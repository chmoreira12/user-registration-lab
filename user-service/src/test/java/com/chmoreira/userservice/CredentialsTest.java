package com.chmoreira.userservice;

import com.chmoreira.userservice.security.Credentials;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CredentialsTest {
    @Test
    void normalizesCaseAndWhitespace() {
        assertEquals("ana@example.com", Credentials.email(" Ana@Example.COM "));
    }

    @Test
    void countsUtf8Bytes() {
        assertDoesNotThrow(() -> Credentials.checkPassword("á".repeat(36)));
        assertThrows(Credentials.PasswordTooLongException.class,
                () -> Credentials.checkPassword("á".repeat(37)));
    }
}
