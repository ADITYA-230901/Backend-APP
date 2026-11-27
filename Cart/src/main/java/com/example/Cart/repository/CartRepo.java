package com.example.Cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

import com.example.Cart.DTO.ProductDto;
import com.example.Cart.model.Cart;

@Repository
public interface CartRepo 
    extends JpaRepository<Cart, Long> {
        Cart findByProductId(Long id);
        List<Cart> findByUserId(Long id);
}
