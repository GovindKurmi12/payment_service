package com.gk.ratelimiterservice.repository;

import com.gk.ratelimiterservice.entity.PartialRefund;
import com.gk.ratelimiterservice.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PartialRefundRepository extends JpaRepository<PartialRefund, Long> {

    Optional<PartialRefund> findByRefundId(String refundId);

    List<PartialRefund> findByPaymentId(Long paymentId);

    List<PartialRefund> findByTransactionId(String transactionId);

    List<PartialRefund> findByRefundStatus(PaymentStatus refundStatus);
}

