package com.example.ecommerce.webhook;

import com.example.ecommerce.dto.PaymentWebhookRequest;
import com.example.ecommerce.service.OrderService;
import com.example.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class PaymentWebhookController {

    private final PaymentService paymentSvc;
    private final OrderService orderSvc;

    @PostMapping("/payment")
    public void handlePaymentCallback(@RequestBody PaymentWebhookRequest payload) {
        paymentSvc.updatePaymentStatus(payload.getOrderId(), payload.getStatus());
        
        String orderStatus = "SUCCESS".equals(payload.getStatus()) ? "PAID" : "FAILED";
        orderSvc.changeOrderStatus(payload.getOrderId(), orderStatus);
    }
}
