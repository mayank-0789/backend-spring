package com.example.ecommerce.service;

import com.example.ecommerce.dto.PaymentRequest;
import com.example.ecommerce.model.Payment;
import com.example.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final MockPaymentClient paymentClient;

    public Payment initiatePayment(PaymentRequest req) {
        Payment payment = paymentRepo.save(
                Payment.builder()
                        .id(UUID.randomUUID().toString())
                        .orderId(req.getOrderId())
                        .amount(req.getAmount())
                        .status("PENDING")
                        .paymentId("pay_" + UUID.randomUUID().toString().substring(0, 12))
                        .createdAt(Instant.now())
                        .build()
        );

        paymentClient.processPayment(payment);
        return payment;
    }

    public Payment findPaymentByOrderId(String orderId) {
        return paymentRepo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + orderId));
    }

    public void updatePaymentStatus(String orderId, String status) {
        Payment payment = findPaymentByOrderId(orderId);
        payment.setStatus(status);
        paymentRepo.save(payment);
    }
}
