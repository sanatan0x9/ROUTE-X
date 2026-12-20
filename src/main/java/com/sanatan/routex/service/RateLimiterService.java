package com.sanatan.routex.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class RateLimiterService {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);

    private static final String LUA_SCRIPT = """
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refill_rate = tonumber(ARGV[2])
            local now = tonumber(ARGV[3])
            local data = redis.call('HMGET', key, 'tokens', 'ts')
            local tokens = tonumber(data[1]) or capacity
            local last_ts = tonumber(data[2]) or now
            local elapsed = math.max(0, now - last_ts)
            tokens = math.min(capacity, tokens + (elapsed * refill_rate))
            local allowed = 0
            if tokens >= 1 then
              tokens = tokens - 1
              allowed = 1
            end
            redis.call('HMSET', key, 'tokens', tokens, 'ts', now)
            redis.call('EXPIRE', key, math.ceil(capacity / math.max(refill_rate, 1)) * 2)
            return {allowed, math.floor(tokens)}
            """;

    private final StringRedisTemplate redisTemplate;
    private final DefaultRedisScript<List> script;
    private final int capacity;
    private final int refillPerSecond;

    public RateLimiterService(
            StringRedisTemplate redisTemplate,
            @Value("${routex.rate-limit.capacity:200}") int capacity,
            @Value("${routex.rate-limit.refill-per-second:100}") int refillPerSecond) {
        this.redisTemplate = redisTemplate;
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
        this.script = new DefaultRedisScript<>(LUA_SCRIPT, List.class);
    }

    public Decision tryAcquire(String clientId) {
        try {
            List<?> res = redisTemplate.execute(
                    script,
                    List.of("routex:rl:" + clientId),
                    String.valueOf(capacity),
                    String.valueOf(refillPerSecond),
                    String.valueOf(Instant.now().getEpochSecond())
            );
            if (res != null && res.size() >= 2) {
                return new Decision(((Number) res.get(0)).longValue() == 1L, ((Number) res.get(1)).longValue());
            }
        } catch (Exception ex) {
            log.warn("Redis rate limiter unavailable, failing open: {}", ex.getMessage());
        }
        return new Decision(true, capacity);
    }

    public record Decision(boolean allowed, long remaining) {}
}
