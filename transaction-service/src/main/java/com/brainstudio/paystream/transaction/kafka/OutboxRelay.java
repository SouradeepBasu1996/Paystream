package com.brainstudio.paystream.transaction.kafka;

import com.brainstudio.paystream.transaction.model.OutboxEvent;
import com.brainstudio.paystream.transaction.repository.OutboxRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private final EventPublisher eventPublisher;
    private final OutboxRepository outboxRepository;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPending(){
        List<OutboxEvent> unpublishedEvents = outboxRepository.findByPublishedAtIsNull();

        for(OutboxEvent event:unpublishedEvents){
            eventPublisher.publish(event.getTopic(),
                    event.getAggregateId().toString(),
                    event.getPayload());

            event.setPublishedAt(Instant.now());
        }

    }
}
