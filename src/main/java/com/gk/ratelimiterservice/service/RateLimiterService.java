package com.gk.ratelimiterservice.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class RateLimiterService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private static final long RATE_LIMIT_REQUESTS = 4;
    private static final long RATE_LIMIT_WINDOW_MINUTES = 1;
    private static final String RATE_LIMIT_KEY_PREFIX = "rate_limit:";
    private static final String BUCKET_TOKENS_SUFFIX = ":tokens";
    private static final String BUCKET_REFILL_TIME_SUFFIX = ":refill_time";

    public RateLimiterService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Check if a request from a specific user/client should be allowed
     * @param identifier unique identifier (userId, IP address, API key, etc.)
     * @return true if request is allowed, false if rate limit exceeded
     */
    public boolean allowRequest(String identifier) {
        String key = RATE_LIMIT_KEY_PREFIX + identifier;

        Bucket bucket = createOrGetBucket(key);
        boolean allowed = bucket.tryConsume(1);

        if (allowed) {
            // Store bucket state in Redis for persistence
            persistBucketState(identifier, bucket);
            log.debug("Request allowed for identifier: {} - remaining tokens: {}", identifier, bucket.getAvailableTokens());
        } else {
            log.warn("Rate limit exceeded for identifier: {}", identifier);
        }

        return allowed;
    }

    /**
     * Get remaining tokens for a specific identifier
     * @param identifier unique identifier
     * @return remaining tokens
     */
    public long getRemainingTokens(String identifier) {
        String key = RATE_LIMIT_KEY_PREFIX + identifier;
        Bucket bucket = createOrGetBucket(key);
        return bucket.getAvailableTokens();
    }

    /**
     * Get rate limit info for a specific identifier
     * @param identifier unique identifier
     * @return RateLimitInfo containing current state
     */
    public RateLimitInfo getRateLimitInfo(String identifier) {
        String key = RATE_LIMIT_KEY_PREFIX + identifier;
        Bucket bucket = createOrGetBucket(key);

        return RateLimitInfo.builder()
                .identifier(identifier)
                .remainingTokens(bucket.getAvailableTokens())
                .totalCapacity(RATE_LIMIT_REQUESTS)
                .window(RATE_LIMIT_WINDOW_MINUTES)
                .build();
    }

    /**
     * Create or get bucket for rate limiting
     * Retrieves from Redis if exists, otherwise creates new bucket
     */
    private Bucket createOrGetBucket(String key) {
        Bucket cachedBucket = buckets.get(key);

        if (cachedBucket != null) {
            return cachedBucket;
        }

        // Try to load bucket state from Redis
        Bucket bucket = loadBucketFromRedis(key);
        if (bucket == null) {
            // Create new bucket if not found in Redis
            bucket = newBucket();
            log.debug("Created new bucket for key: {}", key);
        } else {
            log.debug("Loaded bucket from Redis for key: {}", key);
        }

        buckets.put(key, bucket);
        return bucket;
    }

    /**
     * Load bucket state from Redis
     */
    private Bucket loadBucketFromRedis(String key) {
        try {
            Object tokensObj = redisTemplate.opsForValue().get(key + BUCKET_TOKENS_SUFFIX);
            Object refillTimeObj = redisTemplate.opsForValue().get(key + BUCKET_REFILL_TIME_SUFFIX);

            if (tokensObj != null && refillTimeObj != null) {
                // Reconstruct bucket - just create a fresh one and let Bucket4j handle refills
                // Redis here just tracks the tokens for monitoring
                log.debug("Found bucket state in Redis for key: {}", key);
                return newBucket();
            }
        } catch (Exception e) {
            log.error("Error loading bucket from Redis for key: {}", key, e);
        }
        return null;
    }

    /**
     * Persist bucket state to Redis
     */
    private void persistBucketState(String identifier, Bucket bucket) {
        try {
            String key = RATE_LIMIT_KEY_PREFIX + identifier;
            long remainingTokens = bucket.getAvailableTokens();
            long refillTime = System.currentTimeMillis() + (RATE_LIMIT_WINDOW_MINUTES * 60 * 1000);

            // Store tokens and refill time in Redis with TTL
            redisTemplate.opsForValue().set(key + BUCKET_TOKENS_SUFFIX, remainingTokens, Duration.ofMinutes(RATE_LIMIT_WINDOW_MINUTES + 1));
            redisTemplate.opsForValue().set(key + BUCKET_REFILL_TIME_SUFFIX, refillTime, Duration.ofMinutes(RATE_LIMIT_WINDOW_MINUTES + 1));

            log.debug("Persisted bucket state to Redis for key: {} with {} tokens", key, remainingTokens);
        } catch (Exception e) {
            log.error("Error persisting bucket state to Redis for identifier: {}", identifier, e);
        }
    }

    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.classic(RATE_LIMIT_REQUESTS,
                Refill.intervally(RATE_LIMIT_REQUESTS, Duration.ofMinutes(RATE_LIMIT_WINDOW_MINUTES)));
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Reset rate limit for a specific identifier
     * @param identifier unique identifier
     */
    public void resetRateLimit(String identifier) {
        String key = RATE_LIMIT_KEY_PREFIX + identifier;
        buckets.remove(key);

        // Delete all related Redis keys
        redisTemplate.delete(key + BUCKET_TOKENS_SUFFIX);
        redisTemplate.delete(key + BUCKET_REFILL_TIME_SUFFIX);
        redisTemplate.delete(key);

        log.info("Reset rate limit for identifier: {}", identifier);
    }
}

