package com.brainstudio.paystream.transaction.service;

import com.brainstudio.paystream.transaction.client.AccountServiceClient;
import com.brainstudio.paystream.transaction.client.CreditResult;
import com.brainstudio.paystream.transaction.client.DebitResult;
import com.brainstudio.paystream.transaction.dto.PaymentRequest;
import com.brainstudio.paystream.transaction.dto.PaymentResponse;
import com.brainstudio.paystream.transaction.kafka.EventPublisher;
import com.brainstudio.paystream.transaction.model.Status;
import com.brainstudio.paystream.transaction.model.Transaction;
import com.brainstudio.paystream.transaction.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository repository;
    private final AccountServiceClient accountServiceClient;
    private final EventPublisher eventPublisher;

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
                transaction.setStatus(Status.SCREENING);
                repository.save(transaction);

                eventPublisher.publish("payment-events",
                        transaction.getFromAccountNumber(),
                        "{\"transactionReference\":\"" + transaction.getTransactionReference() + "\",\"status\":\"SCREENING\"}");
            }
            else {
                transaction.setUpdatedAt(Instant.now());
                transaction.setStatus(Status.FAILED);
                transaction.setStatusReason("Transaction Failed : "+creditResult);
                accountServiceClient.credit(paymentRequest.fromAccountNumber(),
                        paymentRequest.amount(),
                        transaction.getTransactionReference()+"-REVERSAL",
                        jwt);
                repository.save(transaction);
            }
        }
        else {
            transaction.setStatus(Status.FAILED);
            transaction.setStatusReason("Debit Failed : "+debitResult);
            transaction.setUpdatedAt(Instant.now());

            repository.save(transaction);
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

    @Transactional
    private void recordTransaction(Transaction transaction){

    }
}
