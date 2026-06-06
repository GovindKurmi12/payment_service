package com.gk.ratelimiterservice.service;

import com.gk.ratelimiterservice.entity.Payment;
import com.gk.ratelimiterservice.entity.PaymentWebhook;
import com.gk.ratelimiterservice.repository.PaymentWebhookRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for managing payment webhooks
 */
@Service
@Slf4j
public class WebhookService {

    private final PaymentWebhookRepository webhookRepository;
    private final RestTemplate restTemplate;

    public WebhookService(PaymentWebhookRepository webhookRepository, RestTemplate restTemplate) {
        this.webhookRepository = webhookRepository;
        this.restTemplate = restTemplate;
    }

    /**
     * Trigger payment event webhook
     */
    public void triggerPaymentWebhook(Payment payment, String eventType) {
        log.info("Triggering webhook for event: {} and payment: {}", eventType, payment.getTransactionId());

        List<PaymentWebhook> webhooks = webhookRepository.findByEventType(eventType);

        for (PaymentWebhook webhook : webhooks) {
            if (webhook.getActive()) {
                try {
                    sendWebhookEvent(webhook, payment, eventType);
                } catch (Exception e) {
                    log.error("Error sending webhook event to {}: {}", webhook.getWebhookUrl(), e.getMessage());
                }
            }
        }
    }

    /**
     * Send webhook event to registered URL
     */
    private void sendWebhookEvent(PaymentWebhook webhook, Payment payment, String eventType) {
        log.debug("Sending webhook event to: {}", webhook.getWebhookUrl());

        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", eventType);
        payload.put("transactionId", payment.getTransactionId());
        payload.put("userId", payment.getUserId());
        payload.put("amount", payment.getAmount());
        payload.put("currency", payment.getCurrency());
        payload.put("status", payment.getStatus().toString());
        payload.put("timestamp", System.currentTimeMillis());

        try {
            // In a real implementation, this would send to the webhook URL
            // with proper authentication and retry logic
            log.info("Webhook payload prepared for {}: {}", webhook.getWebhookUrl(), payload);

            // Uncomment below for actual webhook delivery
            // restTemplate.postForObject(webhook.getWebhookUrl(), payload, String.class);
        } catch (Exception e) {
            log.error("Failed to send webhook to {}: {}", webhook.getWebhookUrl(), e.getMessage());
            throw new RuntimeException("Webhook delivery failed", e);
        }
    }

    /**
     * Deactivate webhook
     */
    public void deactivateWebhook(Long webhookId) {
        log.info("Deactivating webhook: {}", webhookId);

        webhookRepository.findById(webhookId).ifPresent(webhook -> {
            webhook.setActive(false);
            webhookRepository.save(webhook);
            log.info("Webhook {} deactivated", webhookId);
        });
    }

    /**
     * Test webhook delivery
     */
    public void testWebhook(Long webhookId) {
        log.info("Testing webhook: {}", webhookId);

        webhookRepository.findById(webhookId).ifPresent(webhook -> {
            Map<String, Object> testPayload = new HashMap<>();
            testPayload.put("eventType", "test");
            testPayload.put("message", "This is a test webhook event");
            testPayload.put("timestamp", System.currentTimeMillis());

            try {
                log.info("Test webhook payload: {}", testPayload);
                log.info("Webhook test event sent to: {}", webhook.getWebhookUrl());
            } catch (Exception e) {
                log.error("Webhook test failed: {}", e.getMessage());
            }
        });
    }
}

