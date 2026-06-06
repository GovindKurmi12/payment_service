package com.gk.ratelimiterservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartialRefundResponse {
    private String refundId;
    private String transactionId;
    private BigDecimal refundAmount;
    private BigDecimal remainingAmount;
    private String refundStatus;
    private LocalDateTime createdAt;
}

