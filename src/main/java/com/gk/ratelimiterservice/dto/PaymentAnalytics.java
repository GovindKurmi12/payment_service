package com.gk.ratelimiterservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentAnalytics {
    private Long totalTransactions;
    private Long successfulTransactions;
    private Long failedTransactions;
    private Long partiallyRefundedTransactions;
    private BigDecimal totalAmount;
    private BigDecimal averageAmount;
    private BigDecimal successAmount;
    private Map<String, Long> paymentMethodBreakdown;
    private Map<String, Long> statusBreakdown;
    private Double successRate;
    private Double failureRate;
}

