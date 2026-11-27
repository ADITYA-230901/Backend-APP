
package com.example.product_service.service;

import com.example.product_service.Dto.ProductDto;
import com.example.product_service.ExceptionHandler.GenericException;
import com.example.product_service.ExceptionHandler.ProductNotFoundException;
import com.example.product_service.model.Product;
import com.example.product_service.model.ProductCategories;
import com.example.product_service.repository.ProductCategoryRepository;
import com.example.product_service.repository.ProductRepository;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    ProductRepository repo;

    @Mock
    ProductCategoryRepository categoryRepo;

    @InjectMocks
    ProductService service;

    Product p;
    ProductDto dto;
    ProductCategories categories;

    @BeforeEach
    public void init() {
        // Initialize category first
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

    // 1. GET PRODUCT BY ID

    @Test
    public void testGetProductById_Success() {
        Mockito.when(repo.findById(1L))
                .thenReturn(Optional.of(p));

        ProductDto result = service.getProductById(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1L, result.getProductId());
        Assertions.assertEquals("Oneplus Nord 5", result.getProductName());
        Assertions.assertEquals("Smartphone", result.getProductDescription());
        Assertions.assertEquals(22000.00, result.getPrice(), 0.001);
        Assertions.assertEquals(10, result.getQuantity());

        Mockito.verify(repo, Mockito.times(1)).findById(1L);
    }

    @Test
    public void testGetProductById_NotFound() {
        Mockito.when(repo.findById(2L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception = Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> service.getProductById(2L)
        );

        Assertions.assertEquals(
                "Product with id 2 not found",
                exception.getMessage()
        );

        Mockito.verify(repo).findById(2L);
    }

    // 2. GET PRODUCTS BASED ON CATEGORY

    @Test
    public void testGetProductsBasedOnCategory_Success() {
        Mockito.when(repo.findByCategory("Electronics"))
                .thenReturn(Arrays.asList(p));

        List<ProductDto> result =
                service.getProductsBasedOnCategory("Electronics");

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(1L, result.get(0).getProductId());
        Assertions.assertEquals(
                "Oneplus Nord 5", result.get(0).getProductName()
        );
        Assertions.assertEquals(22000.00, result.get(0).getPrice(), 0.001);
        Assertions.assertEquals(10, result.get(0).getQuantity());

        Mockito.verify(repo).findByCategory("Electronics");
    }

    @Test
    public void testGetProductsBasedOnCategory_EmptyResult() {
        Mockito.when(repo.findByCategory("Toys"))
                .thenReturn(Collections.emptyList());

        List<ProductDto> result =
                service.getProductsBasedOnCategory("Toys");

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.isEmpty());

        Mockito.verify(repo).findByCategory("Toys");
    }

    @Test
    public void testGetProductsBasedOnCategory_BlankCategory() {
        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.getProductsBasedOnCategory("")
        );

        Assertions.assertEquals(
                "Category name cannot be empty",
                exception.getMessage()
        );

        Mockito.verify(repo, Mockito.never())
                .findByCategory(Mockito.anyString());
    }

    @Test
    public void testGetProductsBasedOnCategory_NullCategory() {
        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.getProductsBasedOnCategory(null)
        );

        Assertions.assertEquals(
                "Category name cannot be empty",
                exception.getMessage()
        );

        Mockito.verify(repo, Mockito.never())
                .findByCategory(Mockito.anyString());
    }

    @Test
    public void testGetProductsBasedOnCategory_WhitespaceCategory() {
        Assertions.assertThrows(
                GenericException.class,
                () -> service.getProductsBasedOnCategory("   ")
        );

        Mockito.verify(repo, Mockito.never())
                .findByCategory(Mockito.anyString());
    }

    // 3. GET ALL PRODUCTS

    @Test
    public void testGetAllProducts_Success() {
        Mockito.when(repo.findAll())
                .thenReturn(Arrays.asList(p));

        List<Product> result = service.getAllProducts();

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(1L, result.get(0).getProductId());
        Assertions.assertEquals(
                "Oneplus Nord 5", result.get(0).getProductName()
        );

        Mockito.verify(repo).findAll();
    }

    @Test
    public void testGetAllProducts_EmptyList() {
        Mockito.when(repo.findAll())
                .thenReturn(Collections.emptyList());

        ProductNotFoundException exception = Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> service.getAllProducts()
        );

        Assertions.assertEquals(
                "No products found",
                exception.getMessage()
        );

        Mockito.verify(repo).findAll();
    }

    // 4. ADD CATEGORY

    @Test
    public void testAddCategory_NullCategory() {
        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.addCategory(null)
        );

        Assertions.assertEquals(
                "Category cannot be null",
                exception.getMessage()
        );

        Mockito.verify(categoryRepo, Mockito.never())
                .findByCategoryName(Mockito.anyString());

        Mockito.verify(categoryRepo, Mockito.never())
                .save(Mockito.any(ProductCategories.class));
    }

    @Test
    public void testAddCategory_AlreadyExists() {
        Mockito.when(categoryRepo.findByCategoryName("Electronics"))
                .thenReturn(categories);

        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.addCategory(categories)
        );

        Assertions.assertEquals(
                "Category already exists",
                exception.getMessage()
        );

        Mockito.verify(categoryRepo)
                .findByCategoryName("Electronics");

        Mockito.verify(categoryRepo, Mockito.never())
                .save(Mockito.any(ProductCategories.class));
    }

    @Test
    public void testAddCategory_Success() {
        Mockito.when(categoryRepo.findByCategoryName("Electronics"))
                .thenReturn(null);

        Mockito.when(categoryRepo.save(categories))
                .thenReturn(categories);

        ProductCategories result = service.addCategory(categories);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1L, result.getCategoryId());
        Assertions.assertEquals(
                "Electronics", result.getCategoryName()
        );

        Mockito.verify(categoryRepo)
                .findByCategoryName("Electronics");

        Mockito.verify(categoryRepo).save(categories);
    }

    // 5. ADD PRODUCT

    @Test
    public void testAddProduct_NullProduct() {
        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.addProduct(null)
        );

        Assertions.assertEquals(
                "Invalid product request",
                exception.getMessage()
        );

        Mockito.verifyNoInteractions(repo, categoryRepo);
    }

    @Test
    public void testAddProduct_NullCategory() {
        Product productWithoutCategory = new Product(
                2L, "Test Phone", "Test description",
                15000.00, null, 5, null
        );

        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.addProduct(productWithoutCategory)
        );

        Assertions.assertEquals(
                "Invalid product request",
                exception.getMessage()
        );

        Mockito.verifyNoInteractions(repo, categoryRepo);
    }

    @Test
    public void testAddProduct_ExistingCategory() {
        Mockito.when(categoryRepo.findByCategoryName("Electronics"))
                .thenReturn(categories);

        Mockito.when(repo.save(p)).thenReturn(p);

        Product result = service.addProduct(p);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1L, result.getProductId());
        Assertions.assertSame(categories, result.getCategory());

        Mockito.verify(categoryRepo)
                .findByCategoryName("Electronics");

        Mockito.verify(categoryRepo, Mockito.never())
                .save(Mockito.any(ProductCategories.class));

        Mockito.verify(repo).save(p);
    }

    @Test
    public void testAddProduct_NewCategory() {
        Mockito.when(categoryRepo.findByCategoryName("Electronics"))
                .thenReturn(null);

        Mockito.when(categoryRepo.save(categories))
                .thenReturn(categories);

        Mockito.when(repo.save(p)).thenReturn(p);

        Product result = service.addProduct(p);

        Assertions.assertNotNull(result);
        Assertions.assertEquals(1L, result.getProductId());
        Assertions.assertSame(categories, result.getCategory());

        Mockito.verify(categoryRepo)
                .findByCategoryName("Electronics");

        Mockito.verify(categoryRepo).save(categories);

        Mockito.verify(repo).save(p);
    }

    // 6. DELETE PRODUCT

    @Test
    public void testDeleteProduct_Success() {
        Mockito.when(repo.findById(1L))
                .thenReturn(Optional.of(p));

        String result = service.deleteProduct(1L);

        Assertions.assertEquals(
                "Product deleted successfully",
                result
        );

        Mockito.verify(repo).findById(1L);
        Mockito.verify(repo).delete(p);
    }

    @Test
    public void testDeleteProduct_NotFound() {
        Mockito.when(repo.findById(2L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception = Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> service.deleteProduct(2L)
        );

        Assertions.assertEquals(
                "Product not found",
                exception.getMessage()
        );

        Mockito.verify(repo).findById(2L);
        Mockito.verify(repo, Mockito.never())
                .delete(Mockito.any(Product.class));
    }

    // 7. UPDATE QUANTITY

    @Test
    public void testUpdateQuantity_Success() {
        Mockito.when(repo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(p));

        Mockito.when(repo.save(p)).thenReturn(p);

        Integer remainingQuantity = service.updateQuantity(1L, 3);

        Assertions.assertEquals(7, remainingQuantity);
        Assertions.assertEquals(7, p.getQuantity());

        Mockito.verify(repo).findByIdForUpdate(1L);
        Mockito.verify(repo).save(p);
    }

    @Test
    public void testUpdateQuantity_InsufficientQuantity() {
        Mockito.when(repo.findByIdForUpdate(1L))
                .thenReturn(Optional.of(p));

        GenericException exception = Assertions.assertThrows(
                GenericException.class,
                () -> service.updateQuantity(1L, 15)
        );

        Assertions.assertEquals(
                "Insufficient product quantity",
                exception.getMessage()
        );

        // The quantity must remain unchanged.
        Assertions.assertEquals(10, p.getQuantity());

        Mockito.verify(repo).findByIdForUpdate(1L);
        Mockito.verify(repo, Mockito.never())
                .save(Mockito.any(Product.class));
    }

    @Test
    public void testUpdateQuantity_ProductNotFound() {
        Mockito.when(repo.findByIdForUpdate(2L))
                .thenReturn(Optional.empty());

        ProductNotFoundException exception = Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> service.updateQuantity(2L, 3)
        );

        Assertions.assertEquals(
                "Product not found",
                exception.getMessage()
        );

        Mockito.verify(repo).findByIdForUpdate(2L);
        Mockito.verify(repo, Mockito.never())
                .save(Mockito.any(Product.class));
    }
}
