package com.gk.ratelimiterservice.dto;

import com.gk.ratelimiterservice.entity.PaymentStatus;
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
public class PaymentSearchRequest {
    private String userId;
    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private PaymentStatus status;
    private String paymentMethod;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}

