package com.example.Cart.controller;

import com.example.Cart.model.Cart;
import com.example.Cart.service.CartService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@Validated
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/{userId}/{productId}")
    public ResponseEntity<Cart> addToCart(
            @PathVariable @Positive Long userId,
            @PathVariable @Positive Long productId) {
        return ResponseEntity.ok(cartService.addToCart(userId, productId));
    }

    @GetMapping("/v1/{userId}")
    public ResponseEntity<List<Cart>> getUserCart(
            @PathVariable @Positive Long userId) {

        List<Cart> carts = cartService.getAllCartForUser(userId);

        return ResponseEntity.ok(carts);
    }

    @GetMapping("/v1/")
    public ResponseEntity<List<Cart>> getAllCartItems() {

        List<Cart> carts = cartService.getAllCartItems();

        return ResponseEntity.ok(carts);
    }

    @PutMapping("/v1/increase/{itemId}")
    public ResponseEntity<Cart> increaseQuantity(
            @PathVariable @Positive Long itemId) {

        Cart updatedCart = cartService.increaseCartItems(itemId);

        return ResponseEntity.ok(updatedCart);
    }

    @PutMapping("/v1/decrease/{itemId}")
    public ResponseEntity<Cart> decreaseQuantity(
            @PathVariable @Positive Long itemId) {

        Cart updatedCart = cartService.decreaseCartItems(itemId);

        return ResponseEntity.ok(updatedCart);
    }

    @DeleteMapping("/v1/{itemId}")
    public ResponseEntity<String> deleteCartItem(
            @PathVariable @Positive Long itemId) {

        String message = cartService.removeCart(itemId);

        return ResponseEntity.ok(message);
    }

    @GetMapping("/v1/{userId}/{productId}")
    public ResponseEntity<Integer> userParticularProduct(@PathVariable("userId") @Positive Long userID, @PathVariable @Positive  Long productId){
        return ResponseEntity.ok(cartService.userParticularProduct(userID, productId));
    }
}