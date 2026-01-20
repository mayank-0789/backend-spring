package com.example.ecommerce.service;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepo;

    public Product saveProduct(Product prod) {
        prod.setId(UUID.randomUUID().toString());
        return productRepo.save(prod);
    }

    public List<Product> fetchAllProducts() {
        return productRepo.findAll();
    }

    public Product findProductById(String prodId) {
        return productRepo.findById(prodId).orElseThrow(() -> 
            new RuntimeException("Product not found with id: " + prodId));
    }

    public void decrementStock(String prodId, int qty) {
        Product prod = findProductById(prodId);
        if (prod.getStock() < qty) {
            throw new RuntimeException("Insufficient stock for product: " + prodId);
        }
        prod.setStock(prod.getStock() - qty);
        productRepo.save(prod);
    }
}
