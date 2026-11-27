package com.example.product_service.model;

import java.util.*;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_categories")
public class ProductCategories {
    @Id 
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long categoryId;
    @NotBlank
    private String categoryName;
    @OneToMany(mappedBy = "category")
    private List<Product> products;
    @Version 
    private Long version;
}
