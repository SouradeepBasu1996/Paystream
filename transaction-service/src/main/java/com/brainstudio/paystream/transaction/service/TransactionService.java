package com.brainstudio.paystream.transaction.service;

import com.brainstudio.paystream.transaction.client.AccountServiceClient;
import com.brainstudio.paystream.transaction.client.CreditResult;
import com.brainstudio.paystream.transaction.client.DebitResult;
import com.brainstudio.paystream.transaction.dto.PaymentRequest;
import com.brainstudio.paystream.transaction.dto.PaymentResponse;
import com.brainstudio.paystream.transaction.model.EventType;
import com.brainstudio.paystream.transaction.model.OutboxEvent;
import com.brainstudio.paystream.transaction.model.Status;
import com.brainstudio.paystream.transaction.model.Transaction;
import com.brainstudio.paystream.transaction.repository.OutboxRepository;
import com.brainstudio.paystream.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository repository;
    private final AccountServiceClient accountServiceClient;
    private final TransactionStateService transactionStateService;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public PaymentResponse initatePayment(PaymentRequest paymentRequest, String idempotencyKey,String jwt){

        int max_attempt=5;
        Transaction transaction=null;
        if(repository.existsByIdempotencyKey(idempotencyKey)){
            Transaction response = repository.findByIdempotencyKey(idempotencyKey).get();
            return new PaymentResponse(response.getTransactionReference(),
                    response.getFromAccountNumber(),
                    response.getToAccountNumber(),
                    response.getStatus().toString(),
                    response.getCreatedAt(),
                    response.getAmount(),
                    response.getCurrency());

        }

        for(int attempt=1;attempt<=max_attempt;attempt++){
            try{
                transaction = Transaction.builder()
                        .transactionReference(generateTransactionReference())
                        .amount(paymentRequest.amount())
                        .idempotencyKey(idempotencyKey)
                        .fromAccountNumber(paymentRequest.fromAccountNumber())
                        .toAccountNumber(paymentRequest.toAccountNumber())
                        .currency(paymentRequest.currency())
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .status(Status.INITIATED)
                        .build();
                transaction = repository.saveAndFlush(transaction);
                break;

            }catch (DataIntegrityViolationException ex){
                log.warn("Data Collision while transaction");
            }

        }
        DebitResult debitResult = accountServiceClient.debit(paymentRequest.fromAccountNumber(), paymentRequest.amount(),transaction.getTransactionReference(),jwt);

        if(debitResult.equals(DebitResult.SUCCESS)){
            CreditResult creditResult = accountServiceClient.credit(paymentRequest.toAccountNumber(), paymentRequest.amount(),transaction.getTransactionReference(),jwt);
            if (creditResult.equals(CreditResult.SUCCESS)){
               transactionStateService.recordScreeningTransaction(transaction);
            }
            else {
                transaction.setStatus(Status.FAILED);
                transaction.setStatusReason("Transaction Failed : "+creditResult);
                transactionStateService.recordFinalStatus(transaction);
                accountServiceClient.credit(paymentRequest.fromAccountNumber(),
                        paymentRequest.amount(),
                        transaction.getTransactionReference()+"-REVERSAL",
                        jwt);
            }
        }
        else {
            transaction.setStatus(Status.FAILED);
            transaction.setStatusReason("Debit Failed : "+debitResult);
            transactionStateService.recordFinalStatus(transaction);
        }

        return new PaymentResponse(transaction.getTransactionReference(),
                transaction.getFromAccountNumber(),
                transaction.getToAccountNumber(),
                transaction.getStatus().toString(),
                transaction.getCreatedAt(),
                transaction.getAmount(),
                transaction.getCurrency());
    }

    private String generateTransactionReference(){
        long number = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        return "TNX-" + number;
    }

    public void setNotificationUpdate(Transaction transaction){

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
