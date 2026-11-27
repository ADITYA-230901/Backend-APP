package com.example.Cart.service;


import com.example.Cart.DTO.ProductDto;
import com.example.Cart.Exception.AnyException;
import com.example.Cart.Exception.NoItemsFoundException;
import com.example.Cart.Exception.ProductNotFoundException;
import com.example.Cart.FeignClient.ProductServiceClient;
import com.example.Cart.model.Cart;
import com.example.Cart.repository.CartRepo;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.ResponseEntity;

import java.util.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    CartRepo repo;

    @Mock
    ProductServiceClient productservices;

    @InjectMocks
    CartService service;

    Cart cart;
    Cart cart2;
    ProductDto productDto;

    @BeforeEach
    public void init() {

        productDto = new ProductDto(
                1L,
                "Oneplus Nord 5",
                "Smartphone",
                22000.00,
                10
        );

        cart = new Cart();
        cart.setUserId(101L);
        cart.setProductId(1L);
        cart.setQuantity(1);
        cart.setProductName("Oneplus Nord 5");
        cart.setProductDescription("Smartphone");

        cart2 = new Cart();
        cart2.setUserId(101L);
        cart2.setProductId(2L);
        cart2.setQuantity(2);
        cart2.setProductName("Samsung Galaxy");
        cart2.setProductDescription("Android Smartphone");
    }

    // 1. ADD TO CART

    @Test
    public void testAddToCart_Success() {

        Mockito.when(productservices.getProductById(1L))
                .thenReturn(ResponseEntity.ok(productDto));

        Mockito.when(repo.findByProductId(1L))
                .thenReturn(null);

        Mockito.when(repo.save(Mockito.any(Cart.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Cart result = service.addToCart(101L, 1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(101L, result.getUserId());
        Assertions.assertEquals(1L, result.getProductId());
        Assertions.assertEquals(1, result.getQuantity());
        Assertions.assertEquals(
                "Oneplus Nord 5", result.getProductName()
        );
        Assertions.assertEquals(
                "Smartphone", result.getProductDescription()
        );

        Mockito.verify(productservices).getProductById(1L);
        Mockito.verify(repo).findByProductId(1L);
        Mockito.verify(repo).save(Mockito.any(Cart.class));
    }

    @Test
    public void testAddToCart_ProductNotFound() {

        Mockito.when(productservices.getProductById(2L))
                .thenReturn(ResponseEntity.ok(null));

        ProductNotFoundException exception =
                Assertions.assertThrows(
                        ProductNotFoundException.class,
                        () -> service.addToCart(101L, 2L)
                );

        Assertions.assertEquals(
                "Product Not Found",
                exception.getMessage()
        );

        Mockito.verify(productservices).getProductById(2L);

        Mockito.verify(repo, Mockito.never())
                .findByProductId(Mockito.anyLong());

        Mockito.verify(repo, Mockito.never())
                .save(Mockito.any(Cart.class));
    }

    @Test
    public void testAddToCart_ItemAlreadyExists() {

        Mockito.when(productservices.getProductById(1L))
                .thenReturn(ResponseEntity.ok(productDto));

        Mockito.when(repo.findByProductId(1L))
                .thenReturn(cart);

        AnyException exception = Assertions.assertThrows(
                AnyException.class,
                () -> service.addToCart(101L, 1L)
        );

        Assertions.assertEquals(
                "Item is already Added to Cart",
                exception.getMessage()
        );

        Mockito.verify(productservices).getProductById(1L);
        Mockito.verify(repo).findByProductId(1L);

        Mockito.verify(repo, Mockito.never())
                .save(Mockito.any(Cart.class));
    }

    // 2. GET ALL CART ITEMS FOR USER

    @Test
    public void testGetAllCartForUser_Success() {

        Mockito.when(repo.findByUserId(101L))
                .thenReturn(Arrays.asList(cart, cart2));

        List<Cart> result = service.getAllCartForUser(101L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());

        Assertions.assertEquals(
                101L, result.get(0).getUserId()
        );

        Assertions.assertEquals(
                1L, result.get(0).getProductId()
        );

        Assertions.assertEquals(
                "Oneplus Nord 5",
                result.get(0).getProductName()
        );

        Assertions.assertEquals(
                2L, result.get(1).getProductId()
        );

        Mockito.verify(repo).findByUserId(101L);
    }

    @Test
    public void testGetAllCartForUser_EmptyCart() {

        Mockito.when(repo.findByUserId(101L))
                .thenReturn(Collections.emptyList());

        NoItemsFoundException exception =
                Assertions.assertThrows(
                        NoItemsFoundException.class,
                        () -> service.getAllCartForUser(101L)
                );

        Assertions.assertEquals(
                "No Item Present in the Cart",
                exception.getMessage()
        );

        Mockito.verify(repo).findByUserId(101L);
    }

    // 3. GET ALL CART ITEMS

    @Test
    public void testGetAllCartItems_Success() {

        Mockito.when(repo.findAll())
                .thenReturn(Arrays.asList(cart, cart2));

        List<Cart> result = service.getAllCartItems();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.size());

        Assertions.assertEquals(
                1L, result.get(0).getProductId()
        );

        Assertions.assertEquals(
                2L, result.get(1).getProductId()
        );

        Assertions.assertEquals(
                "Oneplus Nord 5",
                result.get(0).getProductName()
        );

        Mockito.verify(repo).findAll();
    }

    @Test
    public void testGetAllCartItems_EmptyList() {

        Mockito.when(repo.findAll())
                .thenReturn(Collections.emptyList());

        NoItemsFoundException exception =
                Assertions.assertThrows(
                        NoItemsFoundException.class,
                        () -> service.getAllCartItems()
                );

        Assertions.assertEquals(
                "Zero Items in the cart",
                exception.getMessage()
        );

        Mockito.verify(repo).findAll();
    }

    // 4. INCREASE CART ITEMS

    @Test
    public void testIncreaseCartItems_Success() {

        cart.setQuantity(1);

        Mockito.when(repo.findById(1L))
                .thenReturn(Optional.of(cart));

        Mockito.when(repo.save(cart))
                .thenReturn(cart);

        Cart result = service.increaseCartItems(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(2, result.getQuantity());
        Assertions.assertEquals(1L, result.getProductId());
        Assertions.assertEquals(
                "Oneplus Nord 5",
                result.getProductName()
        );

        Mockito.verify(repo).findById(1L);
        Mockito.verify(repo).save(cart);
    }

    @Test
    public void testIncreaseCartItems_InvalidCartId() {

        Mockito.when(repo.findById(2L))
                .thenReturn(Optional.empty());

        AnyException exception = Assertions.assertThrows(
                AnyException.class,
                () -> service.increaseCartItems(2L)
        );

        Assertions.assertEquals(
                "Invalid Cart Id",
                exception.getMessage()
        );

        Mockito.verify(repo).findById(2L);

        Mockito.verify(repo, Mockito.never())
                .save(Mockito.any(Cart.class));
    }

    // 5. DECREASE CART ITEMS

    @Test
    public void testDecreaseCartItems_Success() {

        cart.setQuantity(2);

        Mockito.when(repo.findById(1L))
                .thenReturn(Optional.of(cart));

        Mockito.when(repo.save(cart))
                .thenReturn(cart);

        Cart result = service.decreaseCartItems(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.getQuantity());
        Assertions.assertEquals(1L, result.getProductId());
        Assertions.assertEquals(
                "Oneplus Nord 5",
                result.getProductName()
        );

        Mockito.verify(repo).findById(1L);
        Mockito.verify(repo).save(cart);
    }

    @Test
    public void testDecreaseCartItems_InvalidCartId() {

        Mockito.when(repo.findById(2L))
                .thenReturn(Optional.empty());

        AnyException exception = Assertions.assertThrows(
                AnyException.class,
                () -> service.decreaseCartItems(2L)
        );

        Assertions.assertEquals(
                "Invalid Cart Id",
                exception.getMessage()
        );

        Mockito.verify(repo).findById(2L);

        Mockito.verify(repo, Mockito.never())
                .save(Mockito.any(Cart.class));
    }

    // 6. REMOVE CART ITEM

    @Test
    public void testRemoveCart_Success() {

        Mockito.when(repo.existsById(1L))
                .thenReturn(true);

        String result = service.removeCart(1L);

        Assertions.assertEquals(
                "Item deleted",
                result
        );

        Mockito.verify(repo).existsById(1L);
        Mockito.verify(repo).deleteById(1L);
    }

    @Test
    public void testRemoveCart_ItemNotFound() {

        Mockito.when(repo.existsById(2L))
                .thenReturn(false);

        AnyException exception = Assertions.assertThrows(
                AnyException.class,
                () -> service.removeCart(2L)
        );

        Assertions.assertEquals(
                "No Item found",
                exception.getMessage()
        );

        Mockito.verify(repo).existsById(2L);

        Mockito.verify(repo, Mockito.never())
                .deleteById(2L);
    }

    // 7. USER PARTICULAR PRODUCT COUNT

    @Test
    public void testUserParticularProduct_Success() {

        Cart cart3 = new Cart();
        cart3.setUserId(101L);
        cart3.setProductId(1L);
        cart3.setQuantity(1);
        cart3.setProductName("Oneplus Nord 5");
        cart3.setProductDescription("Smartphone");

        List<Cart> carts = Arrays.asList(
                cart, cart2, cart3
        );

        Mockito.when(repo.findByUserId(101L))
                .thenReturn(carts);

        Integer result =
                service.userParticularProduct(101L, 1L);

        Assertions.assertEquals(2, result);

        Mockito.verify(repo).findByUserId(101L);
    }

    @Test
    public void testUserParticularProduct_ProductNotPresent() {

        Mockito.when(repo.findByUserId(101L))
                .thenReturn(Arrays.asList(cart, cart2));

        Integer result =
                service.userParticularProduct(101L, 5L);

        Assertions.assertEquals(0, result);

        Mockito.verify(repo).findByUserId(101L);
    }

    @Test
    public void testUserParticularProduct_EmptyCart() {

        Mockito.when(repo.findByUserId(101L))
                .thenReturn(Collections.emptyList());

        NoItemsFoundException exception =
                Assertions.assertThrows(
                        NoItemsFoundException.class,
                        () -> service.userParticularProduct(101L, 1L)
                );

        Assertions.assertEquals(
                "No Item Present in the Cart",
                exception.getMessage()
        );

        Mockito.verify(repo).findByUserId(101L);
    }
}

