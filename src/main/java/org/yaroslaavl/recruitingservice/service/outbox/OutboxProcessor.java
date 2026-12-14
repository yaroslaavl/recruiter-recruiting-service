package org.yaroslaavl.recruitingservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yaroslaavl.recruitingservice.broker.RecruitingAppNotificationEventPublisher;
import org.yaroslaavl.eventcontract.avro.ChatCreationEvent;
import org.yaroslaavl.eventcontract.avro.ChatCreationRequested;
import org.yaroslaavl.eventcontract.avro.NotificationEvent;
import org.yaroslaavl.eventcontract.avro.Notification;
import org.yaroslaavl.recruitingservice.database.repository.OutboxRepository;
import org.yaroslaavl.recruitingservice.service.saga.SagaOrchestrator;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final RecruitingAppNotificationEventPublisher publisher;
    private final SagaOrchestrator orchestrator;
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processNotification(DomainEventPublisher.OutboxEvent event) {
        try {
            var notification = objectMapper.readValue(
                    event.payload(),
                    Notification.class
            );

            publisher.publishInAppNotificationEvent(
                    NotificationEvent.newBuilder()
                            .setEventID(event.eventID().toString())
                            .setNotification(notification)
                            .build()
            );

            repository.deleteById(event.eventID());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processCommunication(DomainEventPublisher.OutboxEvent event) {
        try {
            var chatCreationRequested = objectMapper.readValue(
                    event.payload(),
                    ChatCreationRequested.class
            );

            orchestrator.publishChatCreationEvent(
                    ChatCreationEvent.newBuilder()
                            .setEventID(event.eventID().toString())
                            .setChatCreationRequested(chatCreationRequested)
                            .build()
            );

            repository.deleteById(event.eventID());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
