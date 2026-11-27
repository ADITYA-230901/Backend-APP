package com.example.order.Dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDto {
    private Long orderid;
    @NotBlank
    private String userName;
    @NotBlank
    private String productName;
    @NotBlank
    private String address;
    @NotBlank
    private String phoneNumber;
    @Email
    private String email;
    @NotNull
    private Double price;
}
