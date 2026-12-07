package com.brainstudio.paystream.notification.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionStateConsumer {
    @KafkaListener(topics = "notification-events", groupId = "notification-service")
    public void consume(String message){
        log.info("CENTRAL BANK : {}",message);
    }
}
