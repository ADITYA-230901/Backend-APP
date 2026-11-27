package com.example.order.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.io.Serializable;

@Entity
@Data
@Table(name="orders")
@NoArgsConstructor
@AllArgsConstructor
public class Order implements Serializable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderid;
    @NotNull
    private Long userId;
    @NotNull
    private Long productId;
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
    @NonNull
    private Double price;
}
