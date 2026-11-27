package com.example.order.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.order.Dto.ProductDto;

import jakarta.validation.constraints.Positive;
@FeignClient(name = "product-service", url = "http://localhost:8081/product")
public interface ProductService {
    @GetMapping("/v1/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable @Positive Long id);
}
