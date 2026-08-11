package org.roomrental.group.RoomieHub.rateLimiter;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.scripting.support.ResourceScriptSource;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;

@Component
public class RedisRateLimiter {

    private static final Logger log = LoggerFactory.getLogger(RedisRateLimiter.class);
    private final StringRedisTemplate redisTemplate;
    private RedisScript<Long> script;

    public RedisRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        ResourceScriptSource scriptSource = new ResourceScriptSource(new ClassPathResource("scripts/token_bucket.lua"));
        this.script = RedisScript.of(scriptSource.getResource(), Long.class);
    }

    /**
     * Evaluates if a request is allowed to pass through the rate limiter.
     *
     * @param clientId The unique string signature tracking the user (IP, session, API Key)
     * @param maxTokens Maximum limit threshold the bucket can physically store
     * @param refillRatePerSec Fractional number of new tokens generated per second
     * @return true if the request is permitted, false if it must be blocked.
     */
    public boolean isAllowed(String clientId, int maxTokens, double refillRatePerSec) {
        // Appends a clear structural prefix inside Redis to keep key namespaces clean
        String key = "rate_limit:" + clientId;

        // Grab current epoch system timestamp in seconds
        long nowSeconds = Instant.now().getEpochSecond();

        try {
            // Fires transaction pipeline over network socket
            Long result = redisTemplate.execute(
                    script,
                    Collections.singletonList(key),          // Maps to KEYS[1] inside Lua
                    String.valueOf(maxTokens),               // Maps to ARGV[1]
                    String.valueOf(refillRatePerSec),        // Maps to ARGV[2]
                    String.valueOf(nowSeconds),              // Maps to ARGV[3]
                    "1"                                      // Maps to ARGV[4] (Deduce 1 token per hit)
            );

            // Check script response payload evaluation
            return result != null && result == 1;

        } catch (Exception e) {
            // Enterprise Best Practice: Fail-Open
            // If Redis times out or disconnects, log it clearly but return true
            // so your core website features don't crash for users.
            log.error("Redis down or connection dropped! Limiter bypassed for uptime safety. Reason: {}", e.getMessage());
            return true;
        }
    }
}
