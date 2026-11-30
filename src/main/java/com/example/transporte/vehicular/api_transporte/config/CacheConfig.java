package com.example.transporte.vehicular.api_transporte.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager(
            @Value("${app.cache.dashboard-ttl-seconds:120}") long dashboardTtlSeconds) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "dashboardResumen",
                "dashboardAnalitico"
        );
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(Duration.ofSeconds(Math.max(1, dashboardTtlSeconds)))
                .recordStats());
        return cacheManager;
    }
}
