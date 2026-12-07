package com.brainstudio.paystream.transaction.service;

import com.brainstudio.paystream.transaction.dto.FraudVerdict;
import com.brainstudio.paystream.transaction.model.Status;
import com.brainstudio.paystream.transaction.model.Transaction;
import com.brainstudio.paystream.transaction.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FraudVerdictConsumer {

    private final ObjectMapper objectMapper;
    private final TransactionRepository transactionRepository;
    private final TransactionStateService transactionStateService;

    @KafkaListener(topics = "fraud-results", groupId = "transaction-service")
    @Transactional
    public void consume(String message){
        log.info("Received verdict from Fraud-Service : {}",message);

        try{
            FraudVerdict verdict = objectMapper.readValue(message,FraudVerdict.class);
            Optional<Transaction> transaction = transactionRepository.findByTransactionReference(verdict.transactionReference());

            if(transaction.isEmpty()){
                log.warn("No transaction found for: {}",verdict.transactionReference());
            }
            else if(transaction.get().getStatus().equals(Status.SCREENING)){
                Transaction tnx = transaction.get();
                tnx.setStatus(verdict.status());
                log.info("FRAUD VERDICT for transaction : {} found : {}",tnx.getTransactionReference(),tnx.getStatus());
                transactionStateService.recordFinalStatus(tnx);
            }
            else{
                log.info("Ignoring verdict for  : {}, already : {}",verdict.transactionReference(),transaction.get().getStatus());
            }
        }
        catch (Exception e){
            log.warn("Failed to process verdict : {}",message,e);
        }


    }
}
