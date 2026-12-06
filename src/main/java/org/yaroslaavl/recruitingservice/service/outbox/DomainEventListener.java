package org.yaroslaavl.recruitingservice.service.outbox;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@RequiredArgsConstructor
public class DomainEventListener {

    private final OutboxProcessor processor;

    @TransactionalEventListener
    public void publish(DomainEventPublisher.OutboxEvent event) {
        processor.process(event);
    }
}
