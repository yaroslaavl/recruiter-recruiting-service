package org.yaroslaavl.recruitingservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yaroslaavl.recruitingservice.broker.RecruitingAppNotificationEventPublisher;
import org.yaroslaavl.recruitingservice.broker.dto.ChatCreationEventDto;
import org.yaroslaavl.recruitingservice.broker.dto.ChatCreationRequested;
import org.yaroslaavl.recruitingservice.broker.dto.NotificationEventDto;
import org.yaroslaavl.recruitingservice.broker.dto.NotificationDto;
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
                    NotificationDto.class
            );

            publisher.publishInAppNotificationEvent(
                    new NotificationEventDto(event.eventID(), notification)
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
                    new ChatCreationEventDto(event.eventID(), chatCreationRequested)
            );

            repository.deleteById(event.eventID());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
