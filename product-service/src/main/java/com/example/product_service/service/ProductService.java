package com.example.product_service.service;

import com.example.product_service.Dto.ProductDto;
import com.example.product_service.ExceptionHandler.GenericException;
import com.example.product_service.ExceptionHandler.ProductNotFoundException;
import com.example.product_service.model.Product;
import com.example.product_service.model.ProductCategories;
import com.example.product_service.repository.ProductCategoryRepository;
import com.example.product_service.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ProductService {

    private final ProductRepository repoProduct;
    private final ProductCategoryRepository repoCategory;

    ProductService(ProductRepository repoProduct,ProductCategoryRepository repoCategory){
        this.repoProduct=repoProduct;
        this.repoCategory=repoCategory;
    }

    public ProductDto getProductById(Long id) {
        Product product = repoProduct.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product with id " + id + " not found"));
        log.debug("Product fetched successfully. productId={}", id);
        return new ProductDto(
                product.getProductId(),
                product.getProductName(),
                product.getProductDescription(),
                product.getPrice(),
                product.getQuantity());
    }


    public List<ProductDto> getProductsBasedOnCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            throw new GenericException("Category name cannot be empty");
        }
        List<Product> products = repoProduct.findByCategory(categoryName);
        List<ProductDto> productsDto=new ArrayList<>();
        for(Product p: products){
            productsDto.add(new ProductDto(p.getProductId(),
                    p.getProductName(),
                    p.getProductDescription(),
                    p.getPrice(),
                    p.getQuantity()));
        }
        log.info("Fetched {} products for category={}", products.size(), categoryName);
        return productsDto;
    }

    public List<Product> getAllProducts() {
        List<Product> products = repoProduct.findAll();
        if (products.isEmpty()) {
            throw new ProductNotFoundException("No products found");
        }
        log.info("Fetched {} products", products.size());
        return products;
    }


    @Transactional
    public ProductCategories addCategory(ProductCategories category) {
        if (category == null) {
            throw new GenericException("Category cannot be null");
        }
        ProductCategories existing = repoCategory.findByCategoryName(category.getCategoryName());
        if (existing != null) {
            throw new GenericException("Category already exists");
        }
        ProductCategories savedCategory = repoCategory.save(category);
        log.info("Category created successfully. categoryId={}",
                savedCategory.getCategoryId());
        return savedCategory;
    }


    @Transactional
    public Product addProduct(Product product) {
        if (product == null || product.getCategory() == null) {
            throw new GenericException("Invalid product request");
        }
        ProductCategories incomingCategory = product.getCategory();
        ProductCategories existingCategory =
                repoCategory.findByCategoryName(incomingCategory.getCategoryName());
        if (existingCategory != null) {
            product.setCategory(existingCategory);
        } else {
            ProductCategories savedCategory = repoCategory.save(incomingCategory);
            product.setCategory(savedCategory);
            log.info("Created new category={}",
                    savedCategory.getCategoryName());
        }

        Product savedProduct = repoProduct.save(product);
        log.info("Product created successfully. productId={}",
                savedProduct.getProductId());
        return savedProduct;
    }

    @Transactional
    public String deleteProduct(Long id) {
        Product product = repoProduct.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));
        repoProduct.delete(product);
        log.info("Product deleted successfully. productId={}", id);
        return "Product deleted successfully";
    }

    @Transactional
    public Integer updateQuantity(Long productId, Integer purchasedQuantity) {
        Product product = repoProduct.findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));
        int remainingQuantity =
                product.getQuantity() - purchasedQuantity;
        if (remainingQuantity < 0) {
            throw new GenericException("Insufficient product quantity");
        }

        product.setQuantity(remainingQuantity);
        repoProduct.save(product);

        log.info("Quantity updated successfully. productId={}, remainingQuantity={}",
                productId, remainingQuantity);
        return remainingQuantity;
    }
}
