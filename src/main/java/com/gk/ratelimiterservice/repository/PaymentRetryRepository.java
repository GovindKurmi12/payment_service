package com.gk.ratelimiterservice.repository;

import com.gk.ratelimiterservice.entity.PaymentRetry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRetryRepository extends JpaRepository<PaymentRetry, Long> {

    Optional<PaymentRetry> findByPaymentId(Long paymentId);

    Optional<PaymentRetry> findByTransactionId(String transactionId);

    @Query("SELECT pr FROM PaymentRetry pr WHERE pr.retryCount < pr.maxRetries AND pr.nextRetryTime <= :now")
    List<PaymentRetry> findPendingRetries(@Param("now") LocalDateTime now);

    @Query("SELECT pr FROM PaymentRetry pr WHERE pr.retryCount >= :retryCount")
    List<PaymentRetry> findByRetryCountGreaterThanOrEqual(@Param("retryCount") Integer retryCount);
}

