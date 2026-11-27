package com.example.Cart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Entity
@Getter
@Setter
public class Cart implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;
    @NotNull
    private Long userId;
    @NotNull
    private Long productId;
    @NotBlank
    private String productName;
    @NotBlank
    private String productDescription;
    @NotNull
    private int quantity;
    @Version
    private Long version;
}
