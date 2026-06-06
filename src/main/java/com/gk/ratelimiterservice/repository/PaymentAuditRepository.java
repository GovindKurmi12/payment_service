package com.gk.ratelimiterservice.repository;

import com.gk.ratelimiterservice.entity.PaymentAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PaymentAuditRepository extends JpaRepository<PaymentAudit, Long> {

    List<PaymentAudit> findByTransactionId(String transactionId);

    List<PaymentAudit> findByPaymentIdOrderByTimestampDesc(Long paymentId);

    @Query("SELECT pa FROM PaymentAudit pa WHERE pa.transactionId = :transactionId AND pa.timestamp >= :startDate AND pa.timestamp <= :endDate")
    List<PaymentAudit> findByTransactionIdAndDateRange(
            @Param("transactionId") String transactionId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}

