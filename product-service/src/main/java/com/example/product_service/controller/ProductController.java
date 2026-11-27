package com.example.product_service.controller;

import com.example.product_service.Dto.ProductDto;
import com.example.product_service.model.Product;
import com.example.product_service.model.ProductCategories;
import com.example.product_service.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService service){
        this.productService=service;
    }

    @GetMapping("/v1/{id}")
    public ResponseEntity<ProductDto> getProductById(
            @PathVariable @Positive Long id) {
        ProductDto product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }


    @GetMapping("/v1/")
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/v1/category/{categoryName}")
    public ResponseEntity<List<ProductDto>> getProductsByCategory(
            @PathVariable @NotBlank String categoryName) {
        List<ProductDto> products =
                productService.getProductsBasedOnCategory(categoryName);
        return ResponseEntity.ok(products);
    }

    @PostMapping("/v1/")
    public ResponseEntity<Product> addProduct(
            @Valid @RequestBody Product product) {
        Product savedProduct = productService.addProduct(product);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedProduct);
    }

    @PostMapping("/v1/category/")
    public ResponseEntity<ProductCategories> addCategory(
            @Valid @RequestBody ProductCategories category) {
        ProductCategories savedCategory =
                productService.addCategory(category);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCategory);
    }

    @DeleteMapping("/v1/{id}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable @Positive Long id) {
        String message = productService.deleteProduct(id);
        return ResponseEntity.ok(message);
    }

    @PutMapping("/v1/{productId}/{quantity}")
    public ResponseEntity<Integer> updateQuantity(
            @PathVariable @Positive Long productId,
            @PathVariable @Positive Integer quantity) {
        Integer remainingQuantity =
                productService.updateQuantity(productId, quantity);
        return ResponseEntity.ok(remainingQuantity);
    }
}
