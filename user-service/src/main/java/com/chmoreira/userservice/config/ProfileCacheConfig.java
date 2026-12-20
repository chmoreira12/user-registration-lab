package com.chmoreira.userservice.config;

import com.chmoreira.userservice.dto.UserResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

@Configuration
@EnableCaching(order = Ordered.HIGHEST_PRECEDENCE)
public class ProfileCacheConfig {
    @Bean
    RedisCacheManagerBuilderCustomizer profiles(ObjectMapper mapper) {
        var serializer = new Jackson2JsonRedisSerializer<>(mapper, UserResponse.class);
        var profile = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(serializer));
        return builder -> builder.withCacheConfiguration("profiles", profile);
    }
}
