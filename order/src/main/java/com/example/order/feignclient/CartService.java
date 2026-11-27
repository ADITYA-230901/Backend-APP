package com.example.order.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.example.order.Dto.Cart;

import jakarta.validation.constraints.Positive;

@FeignClient(name = "cart-service", url = "http://localhost:8083/cart")
public interface CartService {
    @GetMapping("/v1/{userId}/{productId}")
    public ResponseEntity<Integer> userParticularProduct(@PathVariable @Positive Long userId,@PathVariable @Positive Long productId);
    @PutMapping("/v1/decrease/{itemId}")
    public ResponseEntity<Cart> decreaseQuantity(
            @PathVariable @Positive Integer itemId);
}
