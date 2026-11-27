package com.example.Payment.payment.repository;

import com.example.Payment.payment.model.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedEventRepo extends JpaRepository<ProcessedEvent,String> {


}
