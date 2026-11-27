package com.example.Payment.payment.repository;

import com.example.Payment.payment.model.ProcessedPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProcessedPaymentRepo extends JpaRepository<ProcessedPayment,Long> {
    Optional<ProcessedPayment> findByPaymentEventId(String eventId);
}
