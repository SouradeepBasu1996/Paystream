package com.brainstudio.paystream.transaction.service;

import com.brainstudio.paystream.transaction.model.EventType;
import com.brainstudio.paystream.transaction.model.OutboxEvent;
import com.brainstudio.paystream.transaction.model.Status;
import com.brainstudio.paystream.transaction.model.Transaction;
import com.brainstudio.paystream.transaction.repository.OutboxRepository;
import com.brainstudio.paystream.transaction.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TransactionStateService {

    private final TransactionRepository transactionRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void recordScreeningTransaction(Transaction transaction){
        transaction.setStatus(Status.SCREENING);
        transaction.setUpdatedAt(Instant.now());
        transactionRepository.save(transaction);

        String payload;
        try {
            payload = objectMapper.writeValueAsString(Map.of(
                    "transactionReference", transaction.getTransactionReference(),
                    "fromAccountNumber", transaction.getFromAccountNumber(),
                    "amount", transaction.getAmount(),
                    "status", "SCREENING"));
        } catch (JacksonException e) {
            throw new RuntimeException("Failed to serialize event payload", e);
        }

        OutboxEvent event = OutboxEvent.builder()
                .aggregateId(transaction.getId())
                .topic("payment-events")
                .createdAt(Instant.now())
                .eventType(EventType.SCREENING_REQUESTED)
                .payload(payload)
                .build();

        outboxRepository.save(event);
    }

    @Transactional
    public void recordFinalStatus(Transaction transaction){

        transaction.setUpdatedAt(Instant.now());
        transactionRepository.save(transaction);
        OutboxEvent event =null;

        if(transaction.getStatus().equals(Status.FAILED)){
            String payload;
            try {
                payload = objectMapper.writeValueAsString(Map.of(
                        "transactionReference", transaction.getTransactionReference(),
                        "fromAccountNumber", transaction.getFromAccountNumber(),
                        "amount", transaction.getAmount(),
                        "status", "FAILED"));
            } catch (JacksonException e) {
                throw new RuntimeException("Failed to serialize event payload", e);
            }

             event = OutboxEvent.builder()
                    .aggregateId(transaction.getId())
                    .topic("notification-events")
                    .createdAt(Instant.now())
                    .eventType(EventType.PAYMENT_FAILED)
                    .payload(payload)
                    .build();

        } else if (transaction.getStatus().equals(Status.HELD)) {
            String payload;
            try {
                payload = objectMapper.writeValueAsString(Map.of(
                        "transactionReference", transaction.getTransactionReference(),
                        "fromAccountNumber", transaction.getFromAccountNumber(),
                        "amount", transaction.getAmount(),
                        "status", "HELD"));
            } catch (JacksonException e) {
                throw new RuntimeException("Failed to serialize event payload", e);
            }

             event = OutboxEvent.builder()
                    .aggregateId(transaction.getId())
                    .topic("notification-events")
                    .createdAt(Instant.now())
                    .eventType(EventType.PAYMENT_HELD)
                    .payload(payload)
                    .build();

        }
        else {
            String payload;
            try {
                payload = objectMapper.writeValueAsString(Map.of(
                        "transactionReference", transaction.getTransactionReference(),
                        "fromAccountNumber", transaction.getFromAccountNumber(),
                        "amount", transaction.getAmount(),
                        "status", "SUCCESS"));
            } catch (JacksonException e) {
                throw new RuntimeException("Failed to serialize event payload", e);
            }

             event = OutboxEvent.builder()
                    .aggregateId(transaction.getId())
                    .topic("notification-events")
                    .createdAt(Instant.now())
                    .eventType(EventType.PAYMENT_SUCCEEDED)
                    .payload(payload)
                    .build();


        }
        outboxRepository.save(event);
    }
}
