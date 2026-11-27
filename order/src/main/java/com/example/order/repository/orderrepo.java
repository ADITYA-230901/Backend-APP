package com.example.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.order.model.Order;

@Repository
public interface orderrepo extends JpaRepository<Order,Long> {
    
}
