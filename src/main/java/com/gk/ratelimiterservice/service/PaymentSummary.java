package com.gk.ratelimiterservice.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentSummary {
    private String userId;
    private long totalPayments;
    private long successfulPayments;
    private BigDecimal totalAmount;
    private BigDecimal successAmount;
}

