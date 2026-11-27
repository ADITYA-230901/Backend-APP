package com.example.order.Dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    @NotNull
    private Long itemId;
    @NotNull
    private Long userId;
    @NotNull
    private Long productId;
    private String productName;
    private String productDescription;
    private int quantity;
}

