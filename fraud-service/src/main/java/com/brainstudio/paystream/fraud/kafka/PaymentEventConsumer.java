package com.brainstudio.paystream.fraud.kafka;

import com.brainstudio.paystream.fraud.model.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;
    private final EventPublisher eventPublisher;

    @KafkaListener(topics = "payment-events", groupId = "fraud-service")
    public void consume(String message) {
        log.info("Fraud-service received: {}", message);

        String payload;

        try {
            PaymentEvent event = objectMapper.readValue(message,PaymentEvent.class);
            boolean suspicious =screen(event);
            log.info("Screened : {} : {}",event.transactionReference(),
                    suspicious? "SUSPICIOUS":"CLEAN");

            String verdict = suspicious? "HELD":"SUCCESS";

            payload = objectMapper.writeValueAsString(Map.of(
                    "transactionReference", event.transactionReference(),
                    "fromAccountNumber", event.fromAccountNumber(),
                    "amount", event.amount(),
                    "status", verdict));

            eventPublisher.publish("fraud-results",event.transactionReference(),payload);
        }catch (Exception e){
            log.warn("Failed to process event : {}",message,e);
        }
    }

    private boolean screen(PaymentEvent event){
        return event.amount().compareTo(new BigDecimal("500")) > 0;
    }
}
