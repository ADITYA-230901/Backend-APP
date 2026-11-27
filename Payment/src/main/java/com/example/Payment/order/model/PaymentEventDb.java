package com.example.Payment.order.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class PaymentEventDb {
    @Id
    private Long OrderID;
    private String userName;
    private String productName;
    private String address;
    private String phoneNumber;
    private Double price;
    private Integer quantity;
    Status status=Status.PENDING;
    private String email;


}
