package com.example.product_service.repository;

import com.example.product_service.model.ProductCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ProductCategoryRepository extends JpaRepository<ProductCategories,Long> {
    ProductCategories findByCategoryName(String categoryname);
}
