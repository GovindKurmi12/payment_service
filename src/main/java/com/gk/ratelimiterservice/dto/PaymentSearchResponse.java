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
public class PaymentSearchResponse {
    private List<PaymentResponse> payments;
    private Long totalCount;
    private Integer pageNumber;
    private Integer pageSize;
}
