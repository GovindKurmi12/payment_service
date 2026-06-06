package com.gk.ratelimiterservice.repository;

import com.gk.ratelimiterservice.entity.PaymentWebhook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentWebhookRepository extends JpaRepository<PaymentWebhook, Long> {

    List<PaymentWebhook> findByUserId(String userId);

    List<PaymentWebhook> findByUserIdAndActive(String userId, Boolean active);

    List<PaymentWebhook> findByEventType(String eventType);

    Optional<PaymentWebhook> findByWebhookUrl(String webhookUrl);
}

