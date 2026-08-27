package org.roomrental.group.RoomieHub.rateLimiter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    private final RedisRateLimiter rateLimiter;

    public RateLimitInterceptor(RedisRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. Identify the user safely (Extracts real client IP if behind Cloudflare/Nginx proxy)
        String clientIp = request.getHeader("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getRemoteAddr();
        } else {
            clientIp = clientIp.split(",")[0].trim(); // Extract leftmost public IP
        }

        // 2. Define limits: 10 maximum tokens, refills at 2 tokens per second
        int maxTokens = 100;
        double refillRatePerSec = 20.0;

        // 3. Ask the Redis Service for permission
        boolean allowed = rateLimiter.isAllowed(clientIp, maxTokens, refillRatePerSec);

        // 4. If blocked, return a clean HTTP 429 error and stop execution
        if (!allowed) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");
            response.setHeader("Retry-After", "5"); // Hint telling client to wait 5 seconds
            response.getWriter().write("{\"error\": \"Too many requests. Please try again later.\"}");
            return false; // Blocks request from hitting your controller
        }

        return true; // Allows request to continue to your controller
    }
}
