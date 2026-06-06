package com.gk.ratelimiterservice.service;

import com.gk.ratelimiterservice.dto.*;
import com.gk.ratelimiterservice.entity.*;
import com.gk.ratelimiterservice.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentAuditRepository auditRepository;
    private final PartialRefundRepository partialRefundRepository;
    private final PaymentRetryRepository paymentRetryRepository;
    private final PaymentWebhookRepository webhookRepository;
    private final RateLimiterService rateLimiterService;
    private final NotificationService notificationService;
    private final WebhookService webhookService;

    public PaymentService(PaymentRepository paymentRepository,
                         PaymentAuditRepository auditRepository,
                         PartialRefundRepository partialRefundRepository,
                         PaymentRetryRepository paymentRetryRepository,
                         PaymentWebhookRepository webhookRepository,
                         RateLimiterService rateLimiterService,
                         NotificationService notificationService,
                         WebhookService webhookService) {
        this.paymentRepository = paymentRepository;
        this.auditRepository = auditRepository;
        this.partialRefundRepository = partialRefundRepository;
        this.paymentRetryRepository = paymentRetryRepository;
        this.webhookRepository = webhookRepository;
        this.rateLimiterService = rateLimiterService;
        this.notificationService = notificationService;
        this.webhookService = webhookService;
    }

    // ...existing code...

    /**
     * Create a new payment transaction
     * @param paymentRequest the payment request details
     * @return the created payment response
     * @throws IllegalArgumentException if rate limit exceeded or validation fails
     */
    public PaymentResponse createPayment(PaymentRequest paymentRequest) {
        log.info("Creating payment for user: {}", paymentRequest.getUserId());

        // Validate payment request before consuming a rate-limit token.
        validatePaymentRequest(paymentRequest);

        // Check rate limit for the user
        if (!rateLimiterService.allowRequest(paymentRequest.getUserId())) {
            log.warn("Rate limit exceeded for user: {}", paymentRequest.getUserId());
            throw new IllegalArgumentException("Rate limit exceeded. Maximum 4 requests per minute allowed.");
        }

        // Check if transaction already exists
        if (paymentRepository.findByTransactionId(paymentRequest.getTransactionId()).isPresent()) {
            throw new IllegalArgumentException("Transaction ID already exists: " + paymentRequest.getTransactionId());
        }

        // Create payment entity
        Payment payment = Payment.builder()
                .transactionId(paymentRequest.getTransactionId())
                .userId(paymentRequest.getUserId())
                .amount(paymentRequest.getAmount())
                .currency(paymentRequest.getCurrency() != null ? paymentRequest.getCurrency() : "USD")
                .status(PaymentStatus.PENDING)
                .paymentMethod(paymentRequest.getPaymentMethod())
                .description(paymentRequest.getDescription())
                .metadata(paymentRequest.getMetadata())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        log.info("Payment created successfully: {}", savedPayment.getId());

        return mapToPaymentResponse(savedPayment);
    }

    /**
     * Process payment (change status to SUCCESS)
     * @param transactionId the transaction ID
     * @return the updated payment response
     */
    public PaymentResponse processPayment(String transactionId) {
        log.info("Processing payment: {}", transactionId);

        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + transactionId));

        payment.setStatus(PaymentStatus.SUCCESS);
        Payment updatedPayment = paymentRepository.save(payment);

        log.info("Payment processed successfully: {}", transactionId);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Refund a payment
     * @param transactionId the transaction ID
     * @return the updated payment response
     */
    public PaymentResponse refundPayment(String transactionId) {
        log.info("Refunding payment: {}", transactionId);

        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + transactionId));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException("Only successful payments can be refunded");
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        Payment updatedPayment = paymentRepository.save(payment);

        log.info("Payment refunded successfully: {}", transactionId);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Get payment by transaction ID
     * @param transactionId the transaction ID
     * @return the payment response
     */
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + transactionId));
        return mapToPaymentResponse(payment);
    }

    /**
     * Get all payments for a user
     * @param userId the user ID
     * @return list of payment responses
     */
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUser(String userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToPaymentResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get payment count for user within the last hour (for rate limiting check)
     * @param userId the user ID
     * @return count of payments in the last hour
     */
    @Transactional(readOnly = true)
    public long getPaymentCountLastHour(String userId) {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        return paymentRepository.countByUserIdAndCreatedAtAfter(userId, oneHourAgo);
    }

    /**
     * Get user payment summary
     * @param userId the user ID
     * @return payment summary with total amounts
     */
    @Transactional(readOnly = true)
    public PaymentSummary getPaymentSummary(String userId) {
        List<Payment> payments = paymentRepository.findByUserId(userId);

        BigDecimal totalAmount = payments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long successfulPayments = payments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .count();

        BigDecimal successAmount = paymentRepository.sumAmountByUserIdAndStatus(userId, PaymentStatus.SUCCESS)
                .orElse(BigDecimal.ZERO);

        return PaymentSummary.builder()
                .userId(userId)
                .totalPayments(payments.size())
                .successfulPayments(successfulPayments)
                .totalAmount(totalAmount)
                .successAmount(successAmount)
                .build();
    }

    /**
     * Validate payment request
     */
    private void validatePaymentRequest(PaymentRequest paymentRequest) {
        if (paymentRequest.getTransactionId() == null || paymentRequest.getTransactionId().trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID is required");
        }

        if (paymentRequest.getUserId() == null || paymentRequest.getUserId().trim().isEmpty()) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (paymentRequest.getAmount() == null || paymentRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        if (paymentRequest.getAmount().compareTo(new BigDecimal("1000000")) > 0) {
            throw new IllegalArgumentException("Amount exceeds maximum limit");
        }
    }

     /**
      * Map Payment entity to PaymentResponse DTO
      */
    private PaymentResponse mapToPaymentResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .description(payment.getDescription())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    /**
     * Process partial refund for a payment
     */
    public PartialRefundResponse partialRefund(PartialRefundRequest request) {
        log.info("Processing partial refund for transaction: {}", request.getTransactionId());

        Payment payment = paymentRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException("Only successful payments can be refunded");
        }

        if (request.getRefundAmount().compareTo(payment.getAmount()) > 0) {
            throw new IllegalArgumentException("Refund amount exceeds payment amount");
        }

        BigDecimal remainingAmount = payment.getAmount().subtract(request.getRefundAmount());
        String refundId = "REF-" + UUID.randomUUID().toString();

        PartialRefund refund = PartialRefund.builder()
                .refundId(refundId)
                .paymentId(payment.getId())
                .transactionId(payment.getTransactionId())
                .refundAmount(request.getRefundAmount())
                .originalAmount(payment.getAmount())
                .remainingAmount(remainingAmount)
                .refundStatus(PaymentStatus.SUCCESS)
                .reason(request.getReason())
                .build();

        partialRefundRepository.save(refund);

        // Update payment status
        payment.setStatus(PaymentStatus.PARTIALLY_REFUNDED);
        paymentRepository.save(payment);

        // Log audit
        logAudit(payment, PaymentStatus.SUCCESS, PaymentStatus.PARTIALLY_REFUNDED, "Partial refund: " + request.getRefundAmount());

        log.info("Partial refund processed: {}", refundId);
        return mapPartialRefundResponse(refund);
    }

    /**
     * Search and filter payments
     */
    @Transactional(readOnly = true)
    public PaymentSearchResponse searchPayments(PaymentSearchRequest searchRequest) {
        log.info("Searching payments with filters");

        List<Payment> payments = new ArrayList<>();

        if (searchRequest.getStatus() != null && searchRequest.getStartDate() != null && searchRequest.getEndDate() != null) {
            payments = paymentRepository.findByDateRangeAndStatus(
                    searchRequest.getStartDate(),
                    searchRequest.getEndDate(),
                    searchRequest.getStatus()
            );
        } else if (searchRequest.getUserId() != null && searchRequest.getMinAmount() != null && searchRequest.getMaxAmount() != null) {
            payments = paymentRepository.findByUserIdAndAmountRange(
                    searchRequest.getUserId(),
                    searchRequest.getMinAmount(),
                    searchRequest.getMaxAmount()
            );
        } else if (searchRequest.getPaymentMethod() != null && searchRequest.getStatus() != null) {
            payments = paymentRepository.findByPaymentMethodAndStatus(
                    searchRequest.getPaymentMethod(),
                    searchRequest.getStatus()
            );
        } else if (searchRequest.getUserId() != null) {
            payments = paymentRepository.findByUserId(searchRequest.getUserId());
        }

        return PaymentSearchResponse.builder()
                .payments(payments.stream().map(this::mapToPaymentResponse).collect(Collectors.toList()))
                .totalCount((long) payments.size())
                .build();
    }

    /**
     * Process bulk payments
     */
    public List<PaymentResponse> processBulkPayments(List<PaymentRequest> paymentRequests) {
        log.info("Processing {} bulk payments", paymentRequests.size());

        List<PaymentResponse> successfulPayments = new ArrayList<>();

        for (PaymentRequest request : paymentRequests) {
            try {
                PaymentResponse response = createPayment(request);
                successfulPayments.add(response);
            } catch (Exception e) {
                log.error("Error processing bulk payment: {}", e.getMessage());
            }
        }

        return successfulPayments;
    }

    /**
     * Get payment analytics
     */
    @Transactional(readOnly = true)
    public PaymentAnalytics getAnalytics() {
        log.info("Generating payment analytics");

        List<Payment> allPayments = paymentRepository.findAll();
        long totalCount = allPayments.size();

        if (totalCount == 0) {
            return PaymentAnalytics.builder()
                    .totalTransactions(0L)
                    .successfulTransactions(0L)
                    .failedTransactions(0L)
                    .successRate(0.0)
                    .failureRate(0.0)
                    .build();
        }

        long successCount = allPayments.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCESS).count();
        long failedCount = allPayments.stream().filter(p -> p.getStatus() == PaymentStatus.FAILED).count();
        long partialRefunds = allPayments.stream().filter(p -> p.getStatus() == PaymentStatus.PARTIALLY_REFUNDED).count();

        BigDecimal totalAmount = allPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal successAmount = allPayments.stream()
                .filter(p -> p.getStatus() == PaymentStatus.SUCCESS)
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgAmount = totalAmount.divide(new BigDecimal(totalCount), 2, BigDecimal.ROUND_HALF_UP);

        Map<String, Long> paymentMethodBreakdown = allPayments.stream()
                .collect(Collectors.groupingBy(Payment::getPaymentMethod, Collectors.counting()));

        Map<String, Long> statusBreakdown = allPayments.stream()
                .collect(Collectors.groupingBy(p -> p.getStatus().toString(), Collectors.counting()));

        double successRate = (double) successCount / totalCount * 100;
        double failureRate = (double) failedCount / totalCount * 100;

        return PaymentAnalytics.builder()
                .totalTransactions(totalCount)
                .successfulTransactions(successCount)
                .failedTransactions(failedCount)
                .partiallyRefundedTransactions(partialRefunds)
                .totalAmount(totalAmount)
                .averageAmount(avgAmount)
                .successAmount(successAmount)
                .paymentMethodBreakdown(paymentMethodBreakdown)
                .statusBreakdown(statusBreakdown)
                .successRate(successRate)
                .failureRate(failureRate)
                .build();
    }

    /**
     * Retry failed payment
     */
    public PaymentResponse retryPayment(String transactionId) {
        log.info("Retrying payment: {}", transactionId);

        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        Optional<PaymentRetry> retryRecord = paymentRetryRepository.findByPaymentId(payment.getId());

        if (retryRecord.isEmpty() || retryRecord.get().getRetryCount() >= retryRecord.get().getMaxRetries()) {
            throw new IllegalArgumentException("Maximum retries exceeded or no retry record found");
        }

        PaymentRetry retry = retryRecord.get();
        retry.setRetryCount(retry.getRetryCount() + 1);
        retry.setNextRetryTime(LocalDateTime.now().plusMinutes(5));
        paymentRetryRepository.save(retry);

        // Re-attempt payment processing
        payment.setStatus(PaymentStatus.SUCCESS);
        Payment updatedPayment = paymentRepository.save(payment);

        log.info("Payment retried: {}", transactionId);
        return mapToPaymentResponse(updatedPayment);
    }

    /**
     * Register webhook
     */
    public WebhookResponse registerWebhook(String userId, WebhookRequest webhookRequest) {
        log.info("Registering webhook for user: {}", userId);

        PaymentWebhook webhook = PaymentWebhook.builder()
                .userId(userId)
                .webhookUrl(webhookRequest.getWebhookUrl())
                .eventType(webhookRequest.getEventType())
                .secret(UUID.randomUUID().toString())
                .active(true)
                .build();

        PaymentWebhook savedWebhook = webhookRepository.save(webhook);
        return mapWebhookResponse(savedWebhook);
    }

    /**
     * Get payment audit trail
     */
    @Transactional(readOnly = true)
    public List<PaymentAudit> getPaymentAuditTrail(String transactionId) {
        log.info("Fetching audit trail for transaction: {}", transactionId);
        return auditRepository.findByTransactionId(transactionId);
    }

    /**
     * Get payment analyt by user
     */
    @Transactional(readOnly = true)
    public PaymentAnalytics getUserAnalytics(String userId) {
        log.info("Generating user analytics for: {}", userId);

        List<Payment> userPayments = paymentRepository.findByUserId(userId);
        long totalCount = userPayments.size();

        if (totalCount == 0) {
            return PaymentAnalytics.builder()
                    .totalTransactions(0L)
                    .successfulTransactions(0L)
                    .failedTransactions(0L)
                    .successRate(0.0)
                    .failureRate(0.0)
                    .build();
        }

        long successCount = userPayments.stream().filter(p -> p.getStatus() == PaymentStatus.SUCCESS).count();
        long failedCount = userPayments.stream().filter(p -> p.getStatus() == PaymentStatus.FAILED).count();

        BigDecimal totalAmount = userPayments.stream()
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double successRate = (double) successCount / totalCount * 100;
        double failureRate = (double) failedCount / totalCount * 100;

        return PaymentAnalytics.builder()
                .totalTransactions(totalCount)
                .successfulTransactions(successCount)
                .failedTransactions(failedCount)
                .totalAmount(totalAmount)
                .successRate(successRate)
                .failureRate(failureRate)
                .build();
    }

    // Helper methods

    private void logAudit(Payment payment, PaymentStatus oldStatus, PaymentStatus newStatus, String reason) {
        PaymentAudit audit = PaymentAudit.builder()
                .paymentId(payment.getId())
                .transactionId(payment.getTransactionId())
                .previousStatus(oldStatus)
                .newStatus(newStatus)
                .reason(reason)
                .modifiedBy("SYSTEM")
                .build();
        auditRepository.save(audit);
    }

    private PartialRefundResponse mapPartialRefundResponse(PartialRefund refund) {
        return PartialRefundResponse.builder()
                .refundId(refund.getRefundId())
                .transactionId(refund.getTransactionId())
                .refundAmount(refund.getRefundAmount())
                .remainingAmount(refund.getRemainingAmount())
                .refundStatus(refund.getRefundStatus().toString())
                .createdAt(refund.getCreatedAt())
                .build();
    }

    private WebhookResponse mapWebhookResponse(PaymentWebhook webhook) {
        return WebhookResponse.builder()
                .id(webhook.getId())
                .userId(webhook.getUserId())
                .webhookUrl(webhook.getWebhookUrl())
                .eventType(webhook.getEventType())
                .active(webhook.getActive())
                .createdAt(webhook.getCreatedAt())
                .updatedAt(webhook.getUpdatedAt())
                .build();
    }
}

