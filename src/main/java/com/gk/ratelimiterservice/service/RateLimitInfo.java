package com.gk.ratelimiterservice.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RateLimitInfo {
    private String identifier;
    private long remainingTokens;
    private long totalCapacity;
    private long window;
}

