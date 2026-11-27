
package com.example.Payment.service;

import com.example.Payment.order.model.PaymentEventDb;
import com.example.Payment.order.model.Status;
import com.example.Payment.order.repository.OrderOutboxEventRepo;
import com.example.Payment.payment.model.PaymentStatus;
import com.example.Payment.payment.model.ProcessedEvent;
import com.example.Payment.payment.model.ProcessedPayment;
import com.example.Payment.payment.repository.ProcessedEventRepo;
import com.example.Payment.payment.repository.ProcessedPaymentRepo;

import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

@Service
@Slf4j
public class PaymentService {
    private final OrderOutboxEventRepo orderRepo;
    private final ProcessedEventRepo processedEventRepo;
    private final ProcessedPaymentRepo processedPayment;
    private final ObjectMapper objectMapper;

    public PaymentService(
            ProcessedEventRepo processedEventRepo,
            ProcessedPaymentRepo processedPayment,
            ObjectMapper objectMapper,
            OrderOutboxEventRepo ordRepo) {

        this.processedEventRepo = processedEventRepo;
        this.processedPayment = processedPayment;
        this.objectMapper = objectMapper;
        this.orderRepo=ordRepo;
    }

    @Transactional(transactionManager = "orderTransactionManager")
    public void updateStatus(Long orderId){
        Optional<PaymentEventDb> optionalObj= orderRepo.findById(orderId);
        if(optionalObj.isPresent()){
            PaymentEventDb orderObj=optionalObj.get();
            orderObj.setStatus(Status.CONSUMED);
            orderRepo.save(orderObj);
        }
    }

    @KafkaListener(
            topics = "payment-event",
            groupId = "payment_request"
    )
    @Transactional(
            transactionManager = "paymentTransactionManager"
    )
    public void readMessageEvent(String message) {
        try {
            PaymentEventDb obj =
                    objectMapper.readValue(message, PaymentEventDb.class);
            String id = "PAY" + obj.getOrderID();
            Optional<ProcessedEvent> optionalEvent =
                    processedEventRepo.findById(id);

            ProcessedEvent event;

            if (optionalEvent.isPresent()) {
                event = optionalEvent.get();
                if (event.getStatus() != PaymentStatus.PENDING) {

                    log.info("Event with id {} already processed", id);
                    return;
                }
            } else {
                event = new ProcessedEvent();
                event.setPaymentEventid(id);
                event.setStatus(PaymentStatus.PENDING);
            }
            ProcessedPayment pp = new ProcessedPayment(
                    null,
                    obj.getUserName(),
                    obj.getPrice() * obj.getQuantity(),
                    id
            );
            processedPayment.save(pp);
            event.setStatus(PaymentStatus.COMPLETED);
            processedEventRepo.save(event);
            updateStatus(obj.getOrderID());
            log.info("Payment is Processed: {}", pp);

        } catch (Exception e) {

            log.error("Error while processing Kafka message", e);

            throw new RuntimeException(
                    "Payment processing failed", e
            );
        }
    }
    @Transactional(
            transactionManager = "paymentTransactionManager"
    )
    public void refundPayment(String eventId) {

        // 1. Find the processed event
        Optional<ProcessedEvent> optionalEvent =
                processedEventRepo.findById(eventId);

        if (optionalEvent.isEmpty()) {
            throw new RuntimeException(
                    "Payment event not found: " + eventId
            );
        }

        ProcessedEvent event = optionalEvent.get();

        // 2. Check payment status
        if (event.getStatus() == PaymentStatus.REFUND) {
            log.info("Payment already refunded: {}", eventId);
            return;
        }

        if (event.getStatus() != PaymentStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Only completed payments can be refunded"
            );
        }

        ProcessedPayment payment =
                processedPayment.findByPaymentEventId(eventId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Payment record not found: " + eventId
                                )
                        );
        event.setStatus(PaymentStatus.REFUND);
        processedEventRepo.save(event);
        log.info("Payment refunded successfully: {}", eventId);
    }
}
