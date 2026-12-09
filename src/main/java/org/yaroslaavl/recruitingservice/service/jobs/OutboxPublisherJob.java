package org.yaroslaavl.recruitingservice.service.jobs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.yaroslaavl.recruitingservice.database.entity.Outbox;
import org.yaroslaavl.recruitingservice.database.entity.enums.OutboxEventType;
import org.yaroslaavl.recruitingservice.database.repository.OutboxRepository;
import org.yaroslaavl.recruitingservice.service.outbox.DomainEventPublisher;
import org.yaroslaavl.recruitingservice.service.outbox.OutboxProcessor;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisherJob {

    private final OutboxProcessor processor;
    private final OutboxRepository repository;
    private final PlatformTransactionManager transactionManager;

    @Scheduled(fixedDelayString = "${outbox.publish-delay-ms:5000}")
    public void publishProblemMessage() {
        log.info("Attempting to send problem message");
        List<Outbox> message = repository.findAll();

        for (Outbox outbox : message) {
            try {
                if (outbox.getEventType() == OutboxEventType.NOTIFICATION) {
                    processor.processNotification(new DomainEventPublisher.OutboxEvent(outbox.getId(), outbox.getPayload()));
                } else {
                    processor.processCommunication(new DomainEventPublisher.OutboxEvent(outbox.getId(), outbox.getPayload()));
                }
            } catch (Exception e) {
                TransactionTemplate transaction = new TransactionTemplate(transactionManager);
                transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
                transaction.executeWithoutResult(status -> repository.incrementAttemptCount(outbox.getId()));
            }
        }
    }
}
