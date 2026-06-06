package com.gk.ratelimiterservice.interceptor;

import com.gk.ratelimiterservice.service.RateLimitInfo;
import com.gk.ratelimiterservice.service.RateLimiterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class RateLimitingInterceptor implements HandlerInterceptor {

    private final RateLimiterService rateLimiterService;

    public RateLimitingInterceptor(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Extract identifier (can be user ID, API key, or IP address)
        String identifier = extractIdentifier(request);

        if (identifier != null && shouldApplyRateLimit(request)) {
            // Get rate limit info
            RateLimitInfo info = rateLimiterService.getRateLimitInfo(identifier);

            // Add rate limit headers to response
            response.addHeader("X-RateLimit-Limit", String.valueOf(info.getTotalCapacity()));
            response.addHeader("X-RateLimit-Remaining", String.valueOf(info.getRemainingTokens()));
            response.addHeader("X-RateLimit-Window", String.valueOf(info.getWindow()) + "m");
        }

        return true;
    }

    /**
     * Extract identifier from request (can be customized based on your needs)
     */
    private String extractIdentifier(HttpServletRequest request) {
        // Try to get user ID from header
        String userId = request.getHeader("X-User-Id");
        if (userId != null && !userId.isEmpty()) {
            return userId;
        }

        // Try to get API key from header
        String apiKey = request.getHeader("X-API-Key");
        if (apiKey != null && !apiKey.isEmpty()) {
            return apiKey;
        }

        // Fall back to IP address
        return getClientIpAddress(request);
    }

    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0];
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    /**
     * Determine if rate limit should be applied to this request
     */
    private boolean shouldApplyRateLimit(HttpServletRequest request) {
        String path = request.getRequestURI();

        // Don't apply rate limit to health check and rate-limit info endpoints
        return !path.contains("/health") && !path.contains("/rate-limit");
    }
}

