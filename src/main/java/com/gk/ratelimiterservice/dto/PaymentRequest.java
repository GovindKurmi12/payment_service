package com.gk.ratelimiterservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {
    private String transactionId;
    private String userId;
    private BigDecimal amount;
    private String currency;
    private String paymentMethod;
    private String description;
    private String metadata;
}

