
package com.example.order.service;

import com.example.order.model.PaymentEventDb;
import com.example.order.model.Status;
import com.example.order.repository.PaymentEventRepo;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.concurrent.TimeUnit;

import com.example.order.Dto.Cart;
import com.example.order.Dto.OrderDto;
import com.example.order.Dto.ProductDto;
import com.example.order.Dto.UserDto;
import com.example.order.exceptionhandler.CartEmpty;
import com.example.order.exceptionhandler.ProductNotFounndException;
import com.example.order.exceptionhandler.UserNotFoundException;
import com.example.order.feignclient.CartService;
import com.example.order.feignclient.ProductService;
import com.example.order.feignclient.UserService;
import com.example.order.model.Order;
import com.example.order.repository.orderrepo;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

    private final orderrepo repo;
    private final ProductService proservice;
    private final UserService userService;
    private final CartService cartS;
    private final KafkaTemplate<Long, PaymentEventDb> kafkaPaymentTemp;
    private final PaymentEventRepo paymentEventDbRepo;


    @Transactional
    @CircuitBreaker(
            name = "CircuitBreakerService",
            fallbackMethod = "CircuitBreakerFallback"
    )
    public OrderDto orderFromBuyNow(Long userId, Long productId) {

        if (userId == null || productId == null) {
            throw new IllegalArgumentException(
                    "User ID and Product ID cannot be null"
            );
        }

        UserDto user = userService.getUserDetail(userId).getBody();

        if (user == null) {
            throw new UserNotFoundException(
                    "User with Id " + userId + " is not present"
            );
        }

        ProductDto product = proservice.getProductById(productId).getBody();

        if (product == null) {
            throw new ProductNotFounndException(
                    "Product with Id " + productId + " is not found"
            );
        }

        Order order = new Order(
                null,
                userId,
                productId,
                user.getName(),
                product.getProductName(),
                user.getAddress(),
                user.getPhoneNumber(),
                user.getEmailAddress(),
                product.getPrice()
        );

        Order savedOrder = repo.save(order);

        log.info(
                "Order created successfully. orderId={}",
                savedOrder.getOrderid()
        );

        PaymentEventDb pymt=new PaymentEventDb(savedOrder.getOrderid(), user.getName(), product.getProductName(), user.getAddress(), user.getPhoneNumber(),product.getPrice(),product.getQuantity(), Status.PENDING,user.getEmailAddress());
        paymentEventDbRepo.save(pymt);

        return convertToOrderDto(savedOrder);
    }

    @Transactional
    @CircuitBreaker(
            name = "CircuitBreakerService",
            fallbackMethod = "CircuitBreakerFallback"
    )
    public OrderDto orderFromCart(Cart cart) {

        if (cart == null ||
                cart.getUserId() == null ||
                cart.getProductId() == null) {

            throw new IllegalArgumentException(
                    "Cart, User ID and Product ID cannot be null"
            );
        }

        Integer itemCount = cartS.userParticularProduct(
                cart.getUserId(),
                cart.getProductId()
        ).getBody();

        if (itemCount == null || itemCount < 1) {
            throw new CartEmpty("Product not added to Cart");
        }

        UserDto userObj = userService
                .getUserDetail(cart.getUserId())
                .getBody();

        if (userObj == null) {
            throw new UserNotFoundException(
                    "User with Id " + cart.getUserId() + " not found"
            );
        }

        ProductDto productObj = proservice
                .getProductById(cart.getProductId())
                .getBody();

        if (productObj == null) {
            throw new ProductNotFounndException(
                    "Product with Id " + cart.getProductId() + " not found"
            );
        }

        Double totalPrice = productObj.getPrice() * itemCount;

        Order order = new Order(
                null,
                userObj.getUserId(),
                productObj.getProductId(),
                userObj.getName(),
                productObj.getProductName(),
                userObj.getAddress(),
                userObj.getPhoneNumber(),
                userObj.getEmailAddress(),
                totalPrice
        );

        Order savedOrder = repo.save(order);

        log.info(
                "Cart order created successfully. orderId={}, quantity={}",
                savedOrder.getOrderid(),
                itemCount
        );

        return convertToOrderDto(savedOrder);
    }

    private OrderDto convertToOrderDto(Order order) {

        return new OrderDto(
                order.getOrderid(),
                order.getUserName(),
                order.getProductName(),
                order.getAddress(),
                order.getPhoneNumber(),
                order.getEmail(),
                order.getPrice()
        );
    }


    public OrderDto CircuitBreakerFallback(
            Long userId,
            Long productId,
            Throwable ex
    ) {

        log.error(
                "Circuit breaker fallback triggered for BuyNow. userId={}, productId={}",
                userId,
                productId,
                ex
        );

        rethrowBusinessException(ex);

        throw new IllegalStateException(
                "Order service is temporarily unavailable. Please try again later.",
                ex
        );
    }


    public OrderDto CircuitBreakerFallback(
            Cart cart,
            Throwable ex
    ) {

        log.error(
                "Circuit breaker fallback triggered for Cart order",
                ex
        );

        rethrowBusinessException(ex);

        throw new IllegalStateException(
                "Order service is temporarily unavailable. Please try again later.",
                ex
        );
    }


    private void rethrowBusinessException(Throwable ex) {

        if (ex instanceof UserNotFoundException ||
                ex instanceof ProductNotFounndException ||
                ex instanceof CartEmpty ||
                ex instanceof IllegalArgumentException) {

            throw (RuntimeException) ex;
        }
    }
    @Transactional
    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        List<PaymentEventDb> events =
                paymentEventDbRepo.findByStatus(Status.PENDING);

        for (PaymentEventDb event : events) {
            try {
                kafkaPaymentTemp.send(
                        "payment-event",
                        event.getOrderID(),
                        event
                ).get(10, TimeUnit.SECONDS);

                event.setStatus(Status.PUBLISHED);

                paymentEventDbRepo.save(event);

                log.info(
                        "Payment event published successfully. orderId={}",
                        event.getOrderID()
                );

            } catch (Exception ex) {
                log.error(
                        "Failed to publish payment event. orderId={}",
                        event.getOrderID(),
                        ex
                );
            }
        }
    }
}
