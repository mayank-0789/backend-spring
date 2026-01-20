package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class MockPaymentClient {

    private final RestTemplate restTemplate;
    private static final String WEBHOOK_URL = "http://localhost:8080/api/webhooks/payment";

    public void processPayment(Payment payment) {
        new Thread(() -> {
            try {
                // simulate payment gateway processing delay
                Thread.sleep(3000);
                
                PaymentWebhookRequest webhookPayload = new PaymentWebhookRequest();
                webhookPayload.setOrderId(payment.getOrderId());
                webhookPayload.setPaymentId(payment.getPaymentId());
                webhookPayload.setStatus("SUCCESS");
                
                restTemplate.postForObject(WEBHOOK_URL, webhookPayload, Void.class);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception ex) {
                // log payment callback failure
                System.err.println("Payment webhook failed: " + ex.getMessage());
            }
        }).start();
    }
}
