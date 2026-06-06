package com.gk.ratelimiterservice.controller;

import com.gk.ratelimiterservice.dto.*;
import com.gk.ratelimiterservice.entity.PaymentAudit;
import com.gk.ratelimiterservice.service.PaymentService;
import com.gk.ratelimiterservice.service.PaymentSummary;
import com.gk.ratelimiterservice.service.RateLimitInfo;
import com.gk.ratelimiterservice.service.RateLimiterService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Payment Operations", description = "Payment creation, processing, refunds, analytics, webhooks, and rate limit APIs")
public class PaymentController {

    private final PaymentService paymentService;
    private final RateLimiterService rateLimiterService;

    public PaymentController(PaymentService paymentService, RateLimiterService rateLimiterService) {
        this.paymentService = paymentService;
        this.rateLimiterService = rateLimiterService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createPayment(@RequestBody PaymentRequest paymentRequest) {
        log.info("Request to create payment for user: {}", paymentRequest.getUserId());

        try {
            PaymentResponse payment = paymentService.createPayment(paymentRequest);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment created successfully");
            response.put("data", payment);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            log.error("Error creating payment: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            if (e.getMessage().contains("Rate limit exceeded")) {
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(errorResponse);
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            log.error("Unexpected error: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "An unexpected error occurred");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get payment by transaction ID
     * GET /api/v1/payments/{transactionId}
     */
    @GetMapping("/{transactionId}")
    public ResponseEntity<Map<String, Object>> getPayment(@PathVariable String transactionId) {
        log.info("Request to get payment: {}", transactionId);

        try {
            PaymentResponse payment = paymentService.getPayment(transactionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", payment);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error getting payment: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
    }

    /**
     * Get all payments for a user
     * GET /api/v1/payments/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getPaymentsByUser(@PathVariable String userId) {
        log.info("Request to get payments for user: {}", userId);

        try {
            List<PaymentResponse> payments = paymentService.getPaymentsByUser(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", payments.size());
            response.put("data", payments);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting user payments: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving payments");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Process a payment
     * PUT /api/v1/payments/{transactionId}/process
     */
    @PutMapping("/{transactionId}/process")
    public ResponseEntity<Map<String, Object>> processPayment(@PathVariable String transactionId) {
        log.info("Request to process payment: {}", transactionId);

        try {
            PaymentResponse payment = paymentService.processPayment(transactionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment processed successfully");
            response.put("data", payment);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error processing payment: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Refund a payment
     * PUT /api/v1/payments/{transactionId}/refund
     */
    @PutMapping("/{transactionId}/refund")
    public ResponseEntity<Map<String, Object>> refundPayment(@PathVariable String transactionId) {
        log.info("Request to refund payment: {}", transactionId);

        try {
            PaymentResponse payment = paymentService.refundPayment(transactionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment refunded successfully");
            response.put("data", payment);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error refunding payment: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get payment summary for a user
     * GET /api/v1/payments/summary/{userId}
     */
    @GetMapping("/summary/{userId}")
    public ResponseEntity<Map<String, Object>> getPaymentSummary(@PathVariable String userId) {
        log.info("Request to get payment summary for user: {}", userId);

        try {
            PaymentSummary summary = paymentService.getPaymentSummary(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", summary);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting payment summary: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving payment summary");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get rate limit information for a user
     * GET /api/v1/payments/rate-limit/{userId}
     */
    @GetMapping("/rate-limit/{userId}")
    public ResponseEntity<Map<String, Object>> getRateLimitInfo(@PathVariable String userId) {
        log.info("Request to get rate limit info for user: {}", userId);

        try {
            RateLimitInfo info = rateLimiterService.getRateLimitInfo(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", info);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting rate limit info: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving rate limit info");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Payment service is running");
        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.ok(response);
    }

    /**
     * Partial refund endpoint
     * PUT /api/v1/payments/refund/partial
     */
    @PutMapping("/refund/partial")
    public ResponseEntity<Map<String, Object>> partialRefund(@RequestBody PartialRefundRequest request) {
        log.info("Request to process partial refund for transaction: {}", request.getTransactionId());

        try {
            PartialRefundResponse refund = paymentService.partialRefund(request);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Partial refund processed successfully");
            response.put("data", refund);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error processing partial refund: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Search and filter payments
     * POST /api/v1/payments/search
     */
    @PostMapping("/search")
    public ResponseEntity<Map<String, Object>> searchPayments(@RequestBody PaymentSearchRequest searchRequest) {
        log.info("Request to search payments");

        try {
            PaymentSearchResponse result = paymentService.searchPayments(searchRequest);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", result);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error searching payments: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error searching payments");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Bulk payment processing
     * POST /api/v1/payments/bulk
     */
    @PostMapping("/bulk")
    public ResponseEntity<Map<String, Object>> bulkPayments(@RequestBody BulkPaymentRequest bulkRequest) {
        log.info("Request to process {} bulk payments", bulkRequest.getPayments().size());

        try {
            List<PaymentResponse> responses = paymentService.processBulkPayments(bulkRequest.getPayments());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Bulk payments processed");
            response.put("count", responses.size());
            response.put("data", responses);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error processing bulk payments: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error processing bulk payments");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Retry failed payment
     * POST /api/v1/payments/{transactionId}/retry
     */
    @PostMapping("/{transactionId}/retry")
    public ResponseEntity<Map<String, Object>> retryPayment(@PathVariable String transactionId) {
        log.info("Request to retry payment: {}", transactionId);

        try {
            PaymentResponse payment = paymentService.retryPayment(transactionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment retry initiated");
            response.put("data", payment);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.error("Error retrying payment: {}", e.getMessage());

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Get analytics
     * GET /api/v1/payments/analytics/dashboard
     */
    @GetMapping("/analytics/dashboard")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        log.info("Request to get payment analytics");

        try {
            PaymentAnalytics analytics = paymentService.getAnalytics();

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", analytics);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting analytics: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving analytics");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get user analytics
     * GET /api/v1/payments/analytics/user/{userId}
     */
    @GetMapping("/analytics/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserAnalytics(@PathVariable String userId) {
        log.info("Request to get user analytics: {}", userId);

        try {
            PaymentAnalytics analytics = paymentService.getUserAnalytics(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", analytics);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting user analytics: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving user analytics");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Register webhook
     * POST /api/v1/payments/webhooks/{userId}
     */
    @PostMapping("/webhooks/{userId}")
    public ResponseEntity<Map<String, Object>> registerWebhook(@PathVariable String userId, @RequestBody WebhookRequest webhookRequest) {
        log.info("Request to register webhook for user: {}", userId);

        try {
            WebhookResponse webhook = paymentService.registerWebhook(userId, webhookRequest);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Webhook registered successfully");
            response.put("data", webhook);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error registering webhook: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error registering webhook");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get payment audit trail
     * GET /api/v1/payments/{transactionId}/audit
     */
    @GetMapping("/{transactionId}/audit")
    public ResponseEntity<Map<String, Object>> getAuditTrail(@PathVariable String transactionId) {
        log.info("Request to get audit trail for transaction: {}", transactionId);

        try {
            List<PaymentAudit> auditTrail = paymentService.getPaymentAuditTrail(transactionId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", auditTrail.size());
            response.put("data", auditTrail);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error getting audit trail: ", e);

            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Error retrieving audit trail");

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
}

