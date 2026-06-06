package com.gk.ratelimiterservice;

import com.gk.ratelimiterservice.dto.PaymentRequest;
import com.gk.ratelimiterservice.entity.PaymentStatus;
import com.gk.ratelimiterservice.repository.PaymentRepository;
import com.gk.ratelimiterservice.service.PaymentService;
import com.gk.ratelimiterservice.service.RateLimiterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class PaymentServiceIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RateLimiterService rateLimiterService;

    private PaymentRequest paymentRequest;

    @BeforeEach
    public void setUp() {
        paymentRepository.deleteAll();
        rateLimiterService.resetRateLimit("test-user-1");

        paymentRequest = PaymentRequest.builder()
                .transactionId("TXN-TEST-001")
                .userId("test-user-1")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .paymentMethod("CREDIT_CARD")
                .description("Test payment")
                .build();
    }

    @Test
    public void testCreatePayment() {
        var response = paymentService.createPayment(paymentRequest);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("TXN-TEST-001", response.getTransactionId());
        assertEquals("test-user-1", response.getUserId());
        assertEquals(PaymentStatus.PENDING, response.getStatus());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
    }

    @Test
    public void testProcessPayment() {
        // Create payment first
        var createdPayment = paymentService.createPayment(paymentRequest);

        // Process the payment
        var processedPayment = paymentService.processPayment("TXN-TEST-001");

        assertNotNull(processedPayment);
        assertEquals(PaymentStatus.SUCCESS, processedPayment.getStatus());
    }

    @Test
    public void testRefundPayment() {
        // Create and process payment
        paymentService.createPayment(paymentRequest);
        paymentService.processPayment("TXN-TEST-001");

        // Refund the payment
        var refundedPayment = paymentService.refundPayment("TXN-TEST-001");

        assertNotNull(refundedPayment);
        assertEquals(PaymentStatus.REFUNDED, refundedPayment.getStatus());
    }

    @Test
    public void testGetPayment() {
        // Create payment
        paymentService.createPayment(paymentRequest);

        // Get payment
        var payment = paymentService.getPayment("TXN-TEST-001");

        assertNotNull(payment);
        assertEquals("TXN-TEST-001", payment.getTransactionId());
    }

    @Test
    public void testGetPaymentsByUser() {
        // Create multiple payments
        paymentRequest.setTransactionId("TXN-TEST-001");
        paymentService.createPayment(paymentRequest);

        paymentRequest.setTransactionId("TXN-TEST-002");
        paymentService.createPayment(paymentRequest);

        // Get all payments for user
        var payments = paymentService.getPaymentsByUser("test-user-1");

        assertNotNull(payments);
        assertTrue(payments.size() >= 2);
    }

    @Test
    public void testPaymentSummary() {
        // Create payment
        paymentService.createPayment(paymentRequest);

        // Get summary
        var summary = paymentService.getPaymentSummary("test-user-1");

        assertNotNull(summary);
        assertEquals("test-user-1", summary.getUserId());
        assertTrue(summary.getTotalPayments() > 0);
    }

    @Test
    public void testInvalidTransactionId() {
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.getPayment("INVALID-TXN-ID");
        });
    }

    @Test
    public void testDuplicateTransactionId() {
        // Create first payment
        paymentService.createPayment(paymentRequest);

        // Try to create another with same transaction ID
        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(paymentRequest);
        });
    }

    @Test
    public void testInvalidAmount() {
        paymentRequest.setAmount(new BigDecimal("0"));

        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(paymentRequest);
        });
    }

    @Test
    public void testMissingUserId() {
        paymentRequest.setUserId(null);

        assertThrows(IllegalArgumentException.class, () -> {
            paymentService.createPayment(paymentRequest);
        });
    }
}

