package com.example.ecommerce.service;

import com.example.ecommerce.model.*;
import com.example.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository orderItemRepo;
    private final ProductService productSvc;

    public Order placeOrder(String userId) {
        List<CartItem> cartItems = cartRepo.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty, cannot place order");
        }

        double orderTotal = 0.0;
        for (CartItem cartItem : cartItems) {
            Product prod = productSvc.findProductById(cartItem.getProductId());
            if (prod.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("Stock unavailable for: " + prod.getName());
            }
            orderTotal += prod.getPrice() * cartItem.getQuantity();
        }

        Order newOrder = orderRepo.save(
                Order.builder()
                        .id(UUID.randomUUID().toString())
                        .userId(userId)
                        .totalAmount(orderTotal)
                        .status("CREATED")
                        .createdAt(Instant.now())
                        .build()
        );

        for (CartItem cartItem : cartItems) {
            Product prod = productSvc.findProductById(cartItem.getProductId());
            orderItemRepo.save(
                    OrderItem.builder()
                            .id(UUID.randomUUID().toString())
                            .orderId(newOrder.getId())
                            .productId(prod.getId())
                            .quantity(cartItem.getQuantity())
                            .price(prod.getPrice())
                            .build()
            );
            productSvc.decrementStock(prod.getId(), cartItem.getQuantity());
        }

        cartRepo.deleteByUserId(userId);
        return newOrder;
    }

    public Order findOrderById(String orderId) {
        return orderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));
    }

    public void changeOrderStatus(String orderId, String newStatus) {
        Order order = findOrderById(orderId);
        order.setStatus(newStatus);
        orderRepo.save(order);
    }
}
