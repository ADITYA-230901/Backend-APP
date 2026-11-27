
package com.example.product_service.controller;

import com.example.product_service.Dto.ProductDto;
import com.example.product_service.model.Product;
import com.example.product_service.model.ProductCategories;
import com.example.product_service.service.ProductService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductService service;

    @Autowired
    private ObjectMapper mapper;

    private Product p;
    private ProductDto dto;
    private ProductCategories categories;

    @BeforeEach
    void init() {
        categories = new ProductCategories(
                1L, "Electronics", new ArrayList<>(), null
        );

        p = new Product(
                1L, "Oneplus Nord 5", "Smartphone",
                22000.00, null, 10, categories
        );

        dto = new ProductDto(
                1L, "Oneplus Nord 5", "Smartphone",
                22000.00, 10
        );
    }

    // 1. Get product by ID
    @Test
    void getProductByIdTest() throws Exception {
        Long id = 1L;

        Mockito.when(service.getProductById(id))
                .thenReturn(dto);

        mvc.perform(get("/product/v1/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.productName")
                        .value("Oneplus Nord 5"))
                .andExpect(jsonPath("$.productDescription")
                        .value("Smartphone"))
                .andExpect(jsonPath("$.price").value(22000.00))
                .andExpect(jsonPath("$.quantity").value(10));

        Mockito.verify(service, Mockito.times(1))
                .getProductById(id);
    }

    // 2. Get all products
    @Test
    void getAllProductsTest() throws Exception {
        List<Product> products = Arrays.asList(p);

        Mockito.when(service.getAllProducts())
                .thenReturn(products);

        mvc.perform(get("/product/v1/")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].productName")
                        .value("Oneplus Nord 5"))
                .andExpect(jsonPath("$[0].price").value(22000.00))
                .andExpect(jsonPath("$[0].quantity").value(10));

        Mockito.verify(service, Mockito.times(1))
                .getAllProducts();
    }

    // 3. Get products by category
    @Test
    void getProductsByCategoryTest() throws Exception {
        List<ProductDto> products = Arrays.asList(dto);

        Mockito.when(service.getProductsBasedOnCategory("Electronics"))
                .thenReturn(products);

        mvc.perform(get("/product/v1/category/{categoryName}",
                        "Electronics")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value(1))
                .andExpect(jsonPath("$[0].productName")
                        .value("Oneplus Nord 5"))
                .andExpect(jsonPath("$[0].price").value(22000.00));

        Mockito.verify(service, Mockito.times(1))
                .getProductsBasedOnCategory("Electronics");
    }

    // 4. Add product
    @Test
    void addProductTest() throws Exception {
        Mockito.when(service.addProduct(Mockito.any(Product.class)))
                .thenReturn(p);

        mvc.perform(post("/product/v1/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(p)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.productName")
                        .value("Oneplus Nord 5"))
                .andExpect(jsonPath("$.price").value(22000.00));

        Mockito.verify(service, Mockito.times(1))
                .addProduct(Mockito.any(Product.class));
    }

    // 5. Add category
    @Test
    void addCategoryTest() throws Exception {
        Mockito.when(service.addCategory(
                        Mockito.any(ProductCategories.class)))
                .thenReturn(categories);

        mvc.perform(post("/product/v1/category/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(categories)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId").value(1))
                .andExpect(jsonPath("$.categoryName")
                        .value("Electronics"));

        Mockito.verify(service, Mockito.times(1))
                .addCategory(Mockito.any(ProductCategories.class));
    }

    // 6. Update product quantity
    @Test
    void updateProductTest() throws Exception {
        Long id = 1L;
        Integer quantity = 15;

        Mockito.when(service.updateQuantity(id, quantity))
                .thenReturn(quantity);

        mvc.perform(put("/product/v1/{productId}/{quantity}",
                        id, quantity))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(content().string("15"));

        Mockito.verify(service, Mockito.times(1))
                .updateQuantity(id, quantity);
    }

    // 7. Delete product
    @Test
    void deleteProductTest() throws Exception {
        Long id = 1L;

        Mockito.when(service.deleteProduct(id))
                .thenReturn("Product deleted successfully");

        mvc.perform(delete("/product/v1/{id}", id))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Product deleted successfully"));

        Mockito.verify(service, Mockito.times(1))
                .deleteProduct(id);
    }
}
