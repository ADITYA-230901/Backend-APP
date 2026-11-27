package com.example.Payment.order.repository;

import com.example.Payment.order.model.PaymentEventDb;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderOutboxEventRepo extends JpaRepository<PaymentEventDb,Long> {
}
