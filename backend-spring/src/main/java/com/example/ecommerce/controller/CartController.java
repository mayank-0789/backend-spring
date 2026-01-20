package com.example.ecommerce.controller;

import com.example.ecommerce.dto.AddToCartRequest;
import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartSvc;

    @PostMapping("/add")
    public CartItem addToCart(@RequestBody AddToCartRequest request) {
        return cartSvc.addItemToCart(request);
    }

    @GetMapping("/{userId}")
    public List<CartItem> viewCart(@PathVariable String userId) {
        return cartSvc.getCartByUserId(userId);
    }

    @DeleteMapping("/{userId}/clear")
    public void emptyCart(@PathVariable String userId) {
        cartSvc.clearUserCart(userId);
    }
}
