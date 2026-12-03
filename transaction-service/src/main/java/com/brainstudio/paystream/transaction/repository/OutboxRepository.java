package com.brainstudio.paystream.transaction.repository;

import com.brainstudio.paystream.transaction.model.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent,Long> {

    List<OutboxEvent> findByPublishedAtIsNull();
}
