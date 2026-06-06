package com.gk.ratelimiterservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkPaymentRequest {
    private List<PaymentRequest> payments;
    private String batchId;
}

@Data
@Builder
class BulkPaymentResponse {
    private String batchId;
    private Integer totalCount;
    private Integer successCount;
    private Integer failureCount;
    private List<PaymentResponse> successfulPayments;
    private List<BulkPaymentError> failedPayments;
}

@Data
@Builder
class BulkPaymentError {
    private Integer index;
    private String error;
    private String transactionId;
}

