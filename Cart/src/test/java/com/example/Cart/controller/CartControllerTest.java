package com.example.Cart.controller;

import com.example.Cart.Exception.GlobalExceptionHandler;
import com.example.Cart.model.Cart;
import com.example.Cart.service.CartService;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@Import({
        CartControllerTest.CacheTestConfig.class,
        GlobalExceptionHandler.class
})
class CartControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CartService cartService;

    private Cart cart;

    @TestConfiguration
    static class CacheTestConfig {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager("Items");
        }
    }

    @BeforeEach
    void init() {

        cart = new Cart(
                1L,
                101L,
                201L,
                "Oneplus Nord 5",
                "Smartphone",
                2,
                0L
        );
    }

    // ==========================================
    // 1. ADD TO CART
    // ==========================================

    @Test
    void testAddToCartSuccessfully() throws Exception {

        when(cartService.addToCart(101L, 201L)).thenReturn(cart);

        mvc.perform(post("/cart/101/201")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemId").value(1))
                .andExpect(jsonPath("$.userId").value(101))
                .andExpect(jsonPath("$.productId").value(201))
                .andExpect(jsonPath("$.productName").value("Oneplus Nord 5"))
                .andExpect(jsonPath("$.productDescription").value("Smartphone"))
                .andExpect(jsonPath("$.quantity").value(2));

        verify(cartService).addToCart(101L, 201L);
    }

    @Test
    void testAddToCartWithZeroUserId() throws Exception {

        mvc.perform(post("/cart/0/201"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testAddToCartWithZeroProductId() throws Exception {

        mvc.perform(post("/cart/101/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testAddToCartWhenServiceThrowsException() throws Exception {

        when(cartService.addToCart(101L, 201L))
                .thenThrow(new RuntimeException("Unable to add item"));

        mvc.perform(post("/cart/101/201"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Unable to add item"));

        verify(cartService).addToCart(101L, 201L);
    }

    // ==========================================
    // 2. GET USER CART
    // ==========================================

    @Test
    void testGetUserCartSuccessfully() throws Exception {

        when(cartService.getAllCartForUser(101L))
                .thenReturn(Arrays.asList(cart));

        mvc.perform(get("/cart/v1/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemId").value(1))
                .andExpect(jsonPath("$[0].userId").value(101))
                .andExpect(jsonPath("$[0].productId").value(201))
                .andExpect(jsonPath("$[0].productName").value("Oneplus Nord 5"))
                .andExpect(jsonPath("$[0].quantity").value(2));

        verify(cartService).getAllCartForUser(101L);
    }

    @Test
    void testGetUserCartWithInvalidUserId() throws Exception {

        mvc.perform(get("/cart/v1/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testGetUserCartWhenNoItemsFound() throws Exception {

        when(cartService.getAllCartForUser(101L))
                .thenThrow(new RuntimeException("No Item Present in the Cart"));

        mvc.perform(get("/cart/v1/101"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error")
                        .value("No Item Present in the Cart"));

        verify(cartService).getAllCartForUser(101L);
    }

    // ==========================================
    // 3. GET ALL CART ITEMS
    // ==========================================

    @Test
    void testGetAllCartItemsSuccessfully() throws Exception {

        when(cartService.getAllCartItems())
                .thenReturn(Arrays.asList(cart));

        mvc.perform(get("/cart/v1/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemId").value(1))
                .andExpect(jsonPath("$[0].productName").value("Oneplus Nord 5"));

        verify(cartService).getAllCartItems();
    }

    @Test
    void testGetAllCartItemsReturnsEmptyList() throws Exception {

        when(cartService.getAllCartItems())
                .thenReturn(Collections.emptyList());

        mvc.perform(get("/cart/v1/"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(cartService).getAllCartItems();
    }

    @Test
    void testGetAllCartItemsWhenNoItemsFound() throws Exception {

        when(cartService.getAllCartItems())
                .thenThrow(new RuntimeException("Zero Items in the cart"));

        mvc.perform(get("/cart/v1/"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Zero Items in the cart"));

        verify(cartService).getAllCartItems();
    }

    // ==========================================
    // 4. INCREASE QUANTITY
    // ==========================================

    @Test
    void testIncreaseQuantitySuccessfully() throws Exception {

        cart.setQuantity(3);

        when(cartService.increaseCartItems(1L)).thenReturn(cart);

        mvc.perform(put("/cart/v1/increase/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemId").value(1))
                .andExpect(jsonPath("$.quantity").value(3));

        verify(cartService).increaseCartItems(1L);
    }

    @Test
    void testIncreaseQuantityWithInvalidItemId() throws Exception {

        mvc.perform(put("/cart/v1/increase/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testIncreaseQuantityWhenItemDoesNotExist() throws Exception {

        when(cartService.increaseCartItems(99L))
                .thenThrow(new RuntimeException("Invalid Cart Id"));

        mvc.perform(put("/cart/v1/increase/99"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Invalid Cart Id"));

        verify(cartService).increaseCartItems(99L);
    }

    // ==========================================
    // 5. DECREASE QUANTITY
    // ==========================================

    @Test
    void testDecreaseQuantitySuccessfully() throws Exception {

        cart.setQuantity(1);

        when(cartService.decreaseCartItems(1L)).thenReturn(cart);

        mvc.perform(put("/cart/v1/decrease/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itemId").value(1))
                .andExpect(jsonPath("$.quantity").value(1));

        verify(cartService).decreaseCartItems(1L);
    }

    @Test
    void testDecreaseQuantityWithInvalidItemId() throws Exception {

        mvc.perform(put("/cart/v1/decrease/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testDecreaseQuantityWhenItemDoesNotExist() throws Exception {

        when(cartService.decreaseCartItems(99L))
                .thenThrow(new RuntimeException("Invalid Cart Id"));

        mvc.perform(put("/cart/v1/decrease/99"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Invalid Cart Id"));

        verify(cartService).decreaseCartItems(99L);
    }

    // ==========================================
    // 6. DELETE CART ITEM
    // ==========================================

    @Test
    void testDeleteCartItemSuccessfully() throws Exception {

        when(cartService.removeCart(1L)).thenReturn("Item deleted");

        mvc.perform(delete("/cart/v1/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Item deleted"));

        verify(cartService).removeCart(1L);
    }

    @Test
    void testDeleteCartItemWithInvalidItemId() throws Exception {

        mvc.perform(delete("/cart/v1/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testDeleteCartItemWhenItemDoesNotExist() throws Exception {

        when(cartService.removeCart(99L))
                .thenThrow(new RuntimeException("No Item found"));

        mvc.perform(delete("/cart/v1/99"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("No Item found"));

        verify(cartService).removeCart(99L);
    }

    // ==========================================
    // 7. PARTICULAR PRODUCT COUNT
    // ==========================================

    @Test
    void testGetParticularProductCountSuccessfully() throws Exception {

        when(cartService.userParticularProduct(101L, 201L))
                .thenReturn(2);

        mvc.perform(get("/cart/v1/101/201"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));

        verify(cartService).userParticularProduct(101L, 201L);
    }

    @Test
    void testGetParticularProductCountWhenProductIsNotInCart() throws Exception {

        when(cartService.userParticularProduct(101L, 999L))
                .thenReturn(0);

        mvc.perform(get("/cart/v1/101/999"))
                .andExpect(status().isOk())
                .andExpect(content().string("0"));

        verify(cartService).userParticularProduct(101L, 999L);
    }

    @Test
    void testGetParticularProductCountWithInvalidUserId() throws Exception {

        mvc.perform(get("/cart/v1/0/201"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testGetParticularProductCountWithInvalidProductId() throws Exception {

        mvc.perform(get("/cart/v1/101/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(cartService);
    }

    @Test
    void testGetParticularProductCountWhenServiceThrowsException() throws Exception {

        when(cartService.userParticularProduct(101L, 201L))
                .thenThrow(new RuntimeException("No Item Present in the Cart"));

        mvc.perform(get("/cart/v1/101/201"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error")
                        .value("No Item Present in the Cart"));

        verify(cartService).userParticularProduct(101L, 201L);
    }
}