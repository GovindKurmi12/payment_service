package com.gk.ratelimiterservice.repository;

import com.gk.ratelimiterservice.entity.Payment;
import com.gk.ratelimiterservice.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByUserId(String userId);

    List<Payment> findByUserIdAndStatus(String userId, PaymentStatus status);

    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.createdAt >= :startDate AND p.createdAt <= :endDate")
    List<Payment> findPaymentsByUserIdAndDateRange(
            @Param("userId") String userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.userId = :userId AND p.status = :status")
    Optional<BigDecimal> sumAmountByUserIdAndStatus(
            @Param("userId") String userId,
            @Param("status") PaymentStatus status
    );

    List<Payment> findByStatus(PaymentStatus status);

    long countByUserIdAndCreatedAtAfter(String userId, LocalDateTime createdAt);

    /**
     * Advanced search methods
     */
    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.amount BETWEEN :minAmount AND :maxAmount")
    List<Payment> findByUserIdAndAmountRange(
            @Param("userId") String userId,
            @Param("minAmount") BigDecimal minAmount,
            @Param("maxAmount") BigDecimal maxAmount
    );

    @Query("SELECT p FROM Payment p WHERE p.paymentMethod = :method AND p.status = :status")
    List<Payment> findByPaymentMethodAndStatus(
            @Param("method") String paymentMethod,
            @Param("status") PaymentStatus status
    );

    @Query("SELECT p FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate AND p.status = :status")
    List<Payment> findByDateRangeAndStatus(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") PaymentStatus status
    );

    @Query("SELECT COUNT(p) FROM Payment p WHERE p.userId = :userId AND p.status = :status")
    long countByUserIdAndStatus(
            @Param("userId") String userId,
            @Param("status") PaymentStatus status
    );

    @Query("SELECT p FROM Payment p WHERE p.userId = :userId AND p.paymentMethod = :method ORDER BY p.createdAt DESC")
    List<Payment> findByUserIdAndPaymentMethod(
            @Param("userId") String userId,
            @Param("method") String paymentMethod
    );
}

