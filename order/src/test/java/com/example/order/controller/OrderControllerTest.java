package com.example.order.controller;

import com.example.order.Dto.Cart;
import com.example.order.Dto.OrderDto;
import com.example.order.service.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper mapper;

    private OrderDto orderDto;
    private Cart cart;

    @BeforeEach
    void init() {

        orderDto = new OrderDto();

        cart = new Cart(
                1L,
                1L,
                1L,
                "Oneplus Nord 5",
                "Smartphone",
                2
        );
    }

    @Test
    void orderFromBuyNowTest() throws Exception {

        Long userId = 1L;
        Long productId = 1L;

        Mockito.when(orderService.orderFromBuyNow(userId, productId))
                .thenReturn(orderDto);

        mvc.perform(post("/orders/v1/{userId}/{productId}",
                        userId, productId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        Mockito.verify(orderService, Mockito.times(1))
                .orderFromBuyNow(userId, productId);
    }

    @Test
    void orderFromCartTest() throws Exception {

        Mockito.when(orderService.orderFromCart(Mockito.any(Cart.class)))
                .thenReturn(orderDto);

        mvc.perform(post("/orders/v1/cart/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(cart))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());

        Mockito.verify(orderService, Mockito.times(1))
                .orderFromCart(Mockito.any(Cart.class));
    }
}

