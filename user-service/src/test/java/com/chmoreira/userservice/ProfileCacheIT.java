package com.chmoreira.userservice;

import com.chmoreira.userservice.dto.RegisterRequest;
import com.chmoreira.userservice.service.UserService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.cache.type=redis")
@ActiveProfiles("test")
class ProfileCacheIT {
    @DynamicPropertySource
    static void redis(DynamicPropertyRegistry props) {
        String port = System.getenv("REDIS_TEST_PORT");
        if (port != null) {
            props.add("spring.data.redis.port", () -> port);
            return;
        }
        var container = new GenericContainer<>("redis:7.4-alpine").withExposedPorts(6379);
        container.start();
        props.add("spring.data.redis.host", container::getHost);
        props.add("spring.data.redis.port", container::getFirstMappedPort);
    }

    @Autowired UserService service;
    @Autowired StringRedisTemplate redis;

    @Test
    void cachesOnlyProfileAndEvictsOnRename() {
        var account = service.register(new RegisterRequest("Ana", UUID.randomUUID() + "@example.com", "senha-local"));
        Long id = account.id();
        String key = "profiles::" + id;
        var first = service.profile(id);
        assertEquals(first, service.profile(id));
        String value = redis.opsForValue().get(key);
        assertNotNull(value);
        assertFalse(value.contains("password"));
        assertTrue(redis.getExpire(key) > 0 && redis.getExpire(key) <= 300);
        service.rename(id, "Lia");
        assertFalse(redis.hasKey(key));
        assertEquals("Lia", service.profile(id).name());
    }
}
