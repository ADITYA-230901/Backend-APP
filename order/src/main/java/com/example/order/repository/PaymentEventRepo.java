package com.example.order.repository;

import com.example.order.model.PaymentEventDb;
import com.example.order.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentEventRepo
        extends JpaRepository<PaymentEventDb, Long> {

    List<PaymentEventDb> findByStatus(Status status);
}
