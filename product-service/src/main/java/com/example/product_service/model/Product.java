package com.example.product_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.Objects;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "products")
public class Product {
    
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long productId;
    @NotBlank
    private String productName;
    @NotEmpty
    private String productDescription;
    @Positive
    private Double price;
    @Version
    private Long version;

    private Integer quantity;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private ProductCategories category;

    public boolean compareProductCategory(ProductCategories categories){
        return Objects.equals(this.category.getCategoryId(),categories.getCategoryId()) && Objects.equals(this.category.getCategoryName(),categories.getCategoryName());
    }
}
