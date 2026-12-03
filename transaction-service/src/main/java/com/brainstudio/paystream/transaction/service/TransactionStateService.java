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
    public void recordTransaction(Transaction transaction){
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
}
