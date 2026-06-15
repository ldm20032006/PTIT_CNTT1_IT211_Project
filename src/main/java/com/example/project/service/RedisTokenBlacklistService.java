package com.example.project.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisTokenBlacklistService implements TokenBlacklistService {

    private static final String KEY_PREFIX = "token:blacklist:";

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;

    private final Map<String, Instant> localBlacklist = new ConcurrentHashMap<>();

    @Override
    public void blacklist(String token) {
        Duration ttl = Duration.between(
                Instant.now(),
                jwtService.extractExpiration(token).toInstant());

        if (ttl.isZero() || ttl.isNegative()) {
            return;
        }

        Instant expiresAt = Instant.now().plus(ttl);
        try {
            redisTemplate.opsForValue().set(
                    buildKey(token),
                    "revoked",
                    ttl);
        } catch (DataAccessException ex) {
            log.warn("Redis unavailable, using in-memory blacklist fallback");
            localBlacklist.put(buildKey(token), expiresAt);
        }
    }

    @Override
    public boolean isBlacklisted(String token) {
        String key = buildKey(token);
        Instant localExpiry = localBlacklist.get(key);
        if (localExpiry != null) {
            if (localExpiry.isAfter(Instant.now())) {
                return true;
            }
            localBlacklist.remove(key);
        }

        try {
            Boolean present = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(present);
        } catch (DataAccessException ex) {
            return localExpiry != null && localExpiry.isAfter(Instant.now());
        }
    }

    private String buildKey(String token) {
        return KEY_PREFIX + token;
    }
}
