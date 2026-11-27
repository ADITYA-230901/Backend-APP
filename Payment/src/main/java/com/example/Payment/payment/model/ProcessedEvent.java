package com.example.Payment.payment.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class ProcessedEvent {
    @Id
    private String paymentEventid;
    private PaymentStatus status=PaymentStatus.PENDING;
}
