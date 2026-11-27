
package com.example.order.service;

import com.example.order.Dto.OrderDto;
import com.example.order.Dto.ProductDto;
import com.example.order.Dto.UserDto;
import com.example.order.exceptionhandler.CartEmpty;
import com.example.order.exceptionhandler.ProductNotFounndException;
import com.example.order.exceptionhandler.UserNotFoundException;
import com.example.order.model.Order;
import com.example.order.repository.orderrepo;
import com.example.order.feignclient.ProductService;
import com.example.order.feignclient.UserService;
import com.example.order.feignclient.CartService;
import com.example.order.Dto.Cart;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private orderrepo repo;

    @Mock
    private ProductService proservice;

    @Mock
    private UserService userService;

    @Mock
    private CartService cartS;

    @Mock
    private KafkaTemplate<Long, PaymentDto> kafkaPaymentTemp;

    @InjectMocks
    private OrderService service;

    private Order order;

    private static final Long USER_ID = 101L;
    private static final Long PRODUCT_ID = 1L;
    private static final Long ORDER_ID = 1L;

    private static final String USER_NAME = "Aditya";
    private static final String PRODUCT_NAME = "Oneplus Nord 5";
    private static final String ADDRESS = "Kolkata";
    private static final String PHONE = "9876543210";
    private static final String EMAIL = "aditya@gmail.com";
    private static final Double PRICE = 22000.00;

    @BeforeEach
    void init() {

        order = new Order(
                ORDER_ID,
                USER_ID,
                PRODUCT_ID,
                USER_NAME,
                PRODUCT_NAME,
                ADDRESS,
                PHONE,
                EMAIL,
                PRICE
        );
    }


    private UserDto createUserDto() {
        UserDto userDto = new UserDto();

        userDto.setName(USER_NAME);
        userDto.setAddress(ADDRESS);
        userDto.setPhoneNumber(PHONE);
        userDto.setEmailAddress(EMAIL);

        return userDto;
    }

    private ProductDto createProductDto() {

        ProductDto productDto = mock(ProductDto.class);

        when(productDto.getProductName()).thenReturn(PRODUCT_NAME);
        when(productDto.getPrice()).thenReturn(PRICE);

        return productDto;
    }

    private void mockUserAndProduct() {
        UserDto userDto = createUserDto();
        ProductDto productDto = createProductDto();

        when(userService.getUserDetail(USER_ID))
                .thenReturn(ResponseEntity.ok(userDto));

        when(proservice.getProductById(PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(productDto));
    }

    @Test
    void testOrderFromBuyNow_Success() {
        mockUserAndProduct();

        when(repo.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);

            return new Order(
                    ORDER_ID,
                    saved.getUserId(),
                    saved.getProductId(),
                    saved.getUserName(),
                    saved.getProductName(),
                    saved.getAddress(),
                    saved.getPhoneNumber(),
                    saved.getEmail(),
                    saved.getPrice()
            );
        });

        OrderDto result = service.orderFromBuyNow(USER_ID, PRODUCT_ID);

        assertNotNull(result);
        assertEquals(ORDER_ID, result.getOrderid());
        assertEquals(USER_NAME, result.getUserName());
        assertEquals(PRODUCT_NAME, result.getProductName());
        assertEquals(PRICE, result.getPrice());

        verify(userService, times(1)).getUserDetail(USER_ID);
        verify(proservice, times(1)).getProductById(PRODUCT_ID);
        verify(repo, times(1)).save(any(Order.class));
    }

    @Test
    void testOrderFromBuyNow_NullUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.orderFromBuyNow(null, PRODUCT_ID)
        );

        verifyNoInteractions(userService, proservice, repo);
    }

    @Test
    void testOrderFromBuyNow_NullProductId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.orderFromBuyNow(USER_ID, null)
        );

        verifyNoInteractions(userService, proservice, repo);
    }

    @Test
    void testOrderFromBuyNow_UserNotFound() {

        when(userService.getUserDetail(USER_ID))
                .thenReturn(ResponseEntity.ok(null));

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.orderFromBuyNow(USER_ID, PRODUCT_ID)
        );

        assertEquals(
                "User with Id " + USER_ID + " is not present",
                exception.getMessage()
        );

        verify(userService, times(1)).getUserDetail(USER_ID);
        verifyNoInteractions(proservice, repo);
    }

    @Test
    void testOrderFromBuyNow_ProductNotFound() {

        when(userService.getUserDetail(USER_ID))
                .thenReturn(ResponseEntity.ok(createUserDto()));

        when(proservice.getProductById(PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(null));

        ProductNotFounndException exception = assertThrows(
                ProductNotFounndException.class,
                () -> service.orderFromBuyNow(USER_ID, PRODUCT_ID)
        );

        assertEquals(
                "Product with Id " + PRODUCT_ID + " is not found",
                exception.getMessage()
        );

        verify(userService, times(1)).getUserDetail(USER_ID);
        verify(proservice, times(1)).getProductById(PRODUCT_ID);
        verify(repo, never()).save(any(Order.class));
    }



    @Test
    void testOrderFromCart_Success() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(USER_ID);
        when(cart.getProductId()).thenReturn(PRODUCT_ID);

        when(cartS.userParticularProduct(USER_ID, PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(2));

        mockUserAndProduct();

        // Important: Return the actual Order object passed to save()
        when(repo.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setOrderid(ORDER_ID);
            return savedOrder;
        });

        OrderDto result = service.orderFromCart(cart);

        assertNotNull(result);
        assertEquals(ORDER_ID, result.getOrderid());
        assertEquals(USER_NAME, result.getUserName());
        assertEquals(PRODUCT_NAME, result.getProductName());
        assertEquals(44000.00, result.getPrice(), 0.01);

        verify(cartS, times(1))
                .userParticularProduct(USER_ID, PRODUCT_ID);

        verify(userService, times(1))
                .getUserDetail(USER_ID);

        verify(proservice, times(1))
                .getProductById(PRODUCT_ID);

        verify(repo, times(1))
                .save(any(Order.class));
    }


    @Test
    void testOrderFromCart_NullCart() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.orderFromCart(null)
        );

        verifyNoInteractions(cartS, userService, proservice, repo);
    }


    @Test
    void testOrderFromCart_NullUserId() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.orderFromCart(cart)
        );

        verifyNoInteractions(cartS, userService, proservice, repo);
    }


    @Test
    void testOrderFromCart_NullProductId() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(USER_ID);
        when(cart.getProductId()).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.orderFromCart(cart)
        );

        verifyNoInteractions(cartS, userService, proservice, repo);
    }

    @Test
    void testOrderFromCart_ZeroItems() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(USER_ID);
        when(cart.getProductId()).thenReturn(PRODUCT_ID);

        when(cartS.userParticularProduct(USER_ID, PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(0));

        assertThrows(
                CartEmpty.class,
                () -> service.orderFromCart(cart)
        );

        verify(cartS, times(1))
                .userParticularProduct(USER_ID, PRODUCT_ID);

        verifyNoInteractions(userService, proservice, repo);
    }

    @Test
    void testOrderFromCart_NullItemCount() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(USER_ID);
        when(cart.getProductId()).thenReturn(PRODUCT_ID);

        when(cartS.userParticularProduct(USER_ID, PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(null));

        assertThrows(
                CartEmpty.class,
                () -> service.orderFromCart(cart)
        );

        verifyNoInteractions(userService, proservice, repo);
    }

    @Test
    void testOrderFromCart_UserNotFound() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(USER_ID);
        when(cart.getProductId()).thenReturn(PRODUCT_ID);

        when(cartS.userParticularProduct(USER_ID, PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(2));

        when(userService.getUserDetail(USER_ID))
                .thenReturn(ResponseEntity.ok(null));

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> service.orderFromCart(cart)
        );

        assertEquals(
                "User with Id " + USER_ID + " not found",
                exception.getMessage()
        );

        verifyNoInteractions(proservice, repo);
    }

    @Test
    void testOrderFromCart_ProductNotFound() {

        Cart cart = mock(Cart.class);

        when(cart.getUserId()).thenReturn(USER_ID);
        when(cart.getProductId()).thenReturn(PRODUCT_ID);

        when(cartS.userParticularProduct(USER_ID, PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(2));

        when(userService.getUserDetail(USER_ID))
                .thenReturn(ResponseEntity.ok(createUserDto()));

        when(proservice.getProductById(PRODUCT_ID))
                .thenReturn(ResponseEntity.ok(null));

        ProductNotFounndException exception = assertThrows(
                ProductNotFounndException.class,
                () -> service.orderFromCart(cart)
        );

        assertEquals(
                "Product with Id " + PRODUCT_ID + " not found",
                exception.getMessage()
        );

        verify(repo, never()).save(any(Order.class));
    }

    @Test
    void testBuyNowFallback_GeneralException() {

        RuntimeException cause = new RuntimeException("Service unavailable");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.CircuitBreakerFallback(
                        USER_ID,
                        PRODUCT_ID,
                        cause
                )
        );

        assertEquals(
                "Order service is temporarily unavailable. Please try again later.",
                exception.getMessage()
        );

        assertEquals(cause, exception.getCause());
    }

    @Test
    void testBuyNowFallback_UserNotFoundException() {

        UserNotFoundException cause =
                new UserNotFoundException("User not found");

        assertThrows(
                UserNotFoundException.class,
                () -> service.CircuitBreakerFallback(
                        USER_ID,
                        PRODUCT_ID,
                        cause
                )
        );
    }


    @Test
    void testCartFallback_GeneralException() {

        Cart cart = mock(Cart.class);

        RuntimeException cause = new RuntimeException("Service unavailable");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.CircuitBreakerFallback(cart, cause)
        );

        assertEquals(
                "Order service is temporarily unavailable. Please try again later.",
                exception.getMessage()
        );

        assertEquals(cause, exception.getCause());
    }

    @Test
    void testCartFallback_CartEmptyException() {

        Cart cart = mock(Cart.class);

        CartEmpty cause = new CartEmpty("Cart is empty");

        assertThrows(
                CartEmpty.class,
                () -> service.CircuitBreakerFallback(cart, cause)
        );
    }


    @Test
    void testPublishPayment_Success() {

        CompletableFuture<SendResult<Long, PaymentDto>> future =
                CompletableFuture.completedFuture(null);

        when(kafkaPaymentTemp.send(
                eq("payment-event"),
                eq(ORDER_ID),
                any(PaymentDto.class)
        )).thenReturn(future);

        assertDoesNotThrow(() -> service.publishPayment(order));

        verify(kafkaPaymentTemp, times(1)).send(
                eq("payment-event"),
                eq(ORDER_ID),
                any(PaymentDto.class)
        );
    }

    @Test
    void testPublishPayment_KafkaFailure() {

        CompletableFuture<SendResult<Long, PaymentDto>> future =
                new CompletableFuture<>();

        future.completeExceptionally(
                new RuntimeException("Kafka unavailable")
        );

        when(kafkaPaymentTemp.send(
                eq("payment-event"),
                eq(ORDER_ID),
                any(PaymentDto.class)
        )).thenReturn(future);

        assertDoesNotThrow(() -> service.publishPayment(order));

        verify(kafkaPaymentTemp, times(1)).send(
                eq("payment-event"),
                eq(ORDER_ID),
                any(PaymentDto.class)
        );
    }
}
