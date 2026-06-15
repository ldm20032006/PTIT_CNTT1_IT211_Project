package com.example.project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisTokenBlacklistService implements TokenBlacklistService {

    private static final String KEY_PREFIX = "token:blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;

    @Override
    public void blacklist(String token) {
        Duration ttl = Duration.between(
                java.time.Instant.now(),
                jwtService.extractExpiration(token).toInstant());

        if (ttl.isNegative() || ttl.isZero()) {
            return;
        }

        redisTemplate.opsForValue().set(
                buildKey(token),
                "revoked",
                ttl);
    }

    @Override
    public boolean isBlacklisted(String token) {
        Boolean present = redisTemplate.hasKey(buildKey(token));
        return Boolean.TRUE.equals(present);
    }

    private String buildKey(String token) {
        return KEY_PREFIX + token;
    }
}
