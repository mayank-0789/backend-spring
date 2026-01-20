package com.example.ecommerce.service;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepo;
    private final ProductRepository productRepo;

    public CartItem addItemToCart(AddToCartRequest req) {
        Product prod = productRepo.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (prod.getStock() < req.getQuantity()) {
            throw new RuntimeException("Not enough stock available");
        }

        return cartRepo.findByUserIdAndProductId(req.getUserId(), req.getProductId())
                .map(existingItem -> {
                    existingItem.setQuantity(existingItem.getQuantity() + req.getQuantity());
                    return cartRepo.save(existingItem);
                })
                .orElseGet(() -> cartRepo.save(
                        CartItem.builder()
                                .id(UUID.randomUUID().toString())
                                .userId(req.getUserId())
                                .productId(req.getProductId())
                                .quantity(req.getQuantity())
                                .build()
                ));
    }

    public List<CartItem> getCartByUserId(String userId) {
        return cartRepo.findByUserId(userId);
    }

    public void clearUserCart(String userId) {
        cartRepo.deleteByUserId(userId);
    }
}
