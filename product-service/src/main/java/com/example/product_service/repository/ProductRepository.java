package com.example.product_service.repository;

import com.example.product_service.Dto.ProductDto;
import com.example.product_service.model.ProductCategories;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import com.example.product_service.model.Product;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface ProductRepository extends JpaRepository<Product,Long>{
    @Query("select p from Product p where p.category.categoryName= :category")
    List<Product> findByCategory(@Param("category") String category);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("Select p from Product p where p.productId= :id")
    public Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
