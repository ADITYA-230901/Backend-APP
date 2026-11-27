package com.example.order.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.example.order.Dto.Cart;
import com.example.order.Dto.OrderDto;
import com.example.order.service.OrderService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    // Order using Buy Now
    @PostMapping("/v1/{userId}/{productId}")
    public ResponseEntity<OrderDto> orderFromBuyNow(
            @PathVariable
            @NotNull(message = "User ID is required")
            @Min(value = 1, message = "User ID must be greater than 0")
            Long userId,

            @PathVariable
            @NotNull(message = "Product ID is required")
            @Min(value = 1, message = "Product ID must be greater than 0")
            Long productId) {

        OrderDto order = orderService.orderFromBuyNow(userId, productId);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    // Order from Cart
    @PostMapping("/v1/cart/")
    public ResponseEntity<OrderDto> orderFromCart(@RequestBody @Valid Cart cart) {

        OrderDto order = orderService.orderFromCart(cart);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }
}
