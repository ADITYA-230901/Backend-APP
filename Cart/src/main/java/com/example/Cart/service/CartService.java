package com.example.Cart.service;

import com.example.Cart.DTO.ProductDto;
import com.example.Cart.Exception.AnyException;
import com.example.Cart.Exception.NoItemsFoundException;
import com.example.Cart.Exception.ProductNotFoundException;
import com.example.Cart.FeignClient.ProductServiceClient;
import com.example.Cart.model.Cart;
import com.example.Cart.repository.CartRepo;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepo repo;
    private final ProductServiceClient productservices;

    @CircuitBreaker(name = "CircuitBreakerService", fallbackMethod = "circuitFallback")
    @Retry(name = "RetryApi", fallbackMethod = "retryFallback")
    @Transactional
    @CachePut(value = "Items", key = "#productId")
    public Cart addToCart(Long userId, Long productId) {
        ProductDto product = productservices.getProductById(productId).getBody();
        if (product == null) {
            log.error("Product Not Found");
            throw new ProductNotFoundException("Product Not Found");
        }

        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(productId);
        cart.setQuantity(1);
        cart.setProductName(product.getProductName());
        cart.setProductDescription(product.getProductDescription());
        if(repo.findByProductId(productId) != null){
            log.error("Item already Exists! ");
            throw new AnyException("Item is already Added to Cart");
        }
        else{
            repo.save(cart);
            log.info("Cart Item added successfully!");
        }

        return cart;
    }

    @Cacheable(value = "Items", key = "#userId")
    public List<Cart> getAllCartForUser(Long userId) {
        List<Cart> carts = repo.findByUserId(userId);
        if (carts.isEmpty()) {
            throw new NoItemsFoundException("No Item Present in the Cart");
        }
        log.info("All Items for User {}", userId);
        return carts;
    }

    public List<Cart> getAllCartItems() {
        List<Cart> carts = repo.findAll();
        if (carts.isEmpty()) {
            throw new NoItemsFoundException("Zero Items in the cart");
        }
        log.info("All Items in the cart");
        return carts;
    }

    @Transactional
    @CachePut(value = "Items", key = "#itemId")
    public Cart increaseCartItems(Long itemId) {
        Cart cart = repo.findById(itemId).orElseThrow(() -> new AnyException("Invalid Cart Id"));
        cart.setQuantity(cart.getQuantity() + 1);
        log.info("Item in the cart increased");
        return repo.save(cart);
    }

    @Transactional
    @CachePut(value = "Items", key = "#itemId")
    public Cart decreaseCartItems(Long itemId) {
        Cart cart = repo.findById(itemId).orElseThrow(() -> new AnyException("Invalid Cart Id"));
        cart.setQuantity(cart.getQuantity() - 1);
        log.info("Item in the cart decreased");
        return repo.save(cart);
    }

    @Transactional
    @CacheEvict(value = "Items", key = "#itemId")
    public String removeCart(Long itemId) {
        if (!repo.existsById(itemId)) {
            throw new AnyException("No Item found");
        }
        repo.deleteById(itemId);
        log.info("Item Removed");
        return "Item deleted";
    }

    public Integer userParticularProduct(Long userID, Long productId) {
        List<Cart> allItemsInUser = getAllCartForUser(userID);
        int count = 0;
        for (Cart l : allItemsInUser) {
            if (l.getProductId().equals(productId)) {
                count++;
            }
        }
        return count;
    }
    private Cart circuitFallback(Long userId, Long productId, Throwable t) {
        log.error("CircuitBreaker fallback triggered: {}", t.getMessage());
        throw new AnyException("Service unavailable, please try later");
    }

    private Cart retryFallback(Long userId, Long productId, Throwable t) {
        log.error("Retry fallback triggered: {}", t.getMessage());
        throw new AnyException("Retry attempts failed, please try later");
    }
}
