package com.chmoreira.userservice.config;

import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheFallback implements CachingConfigurer {
    @Override
    public CacheErrorHandler errorHandler() {
        // Uma leitura que falhou vira cache miss. O PostgreSQL continua disponível.
        return new LoggingCacheErrorHandler();
    }
}
