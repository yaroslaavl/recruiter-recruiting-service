package org.yaroslaavl.recruitingservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.yaroslaavl.recruitingservice.broker.RecruitingAppNotificationEventPublisher;
import org.yaroslaavl.recruitingservice.broker.dto.EventDto;
import org.yaroslaavl.recruitingservice.broker.dto.NotificationDto;
import org.yaroslaavl.recruitingservice.database.repository.OutboxRepository;

@Service
@RequiredArgsConstructor
public class OutboxProcessor {

    private final RecruitingAppNotificationEventPublisher publisher;
    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void process(DomainEventPublisher.OutboxEvent event) {
        try {
            var notification = objectMapper.readValue(
                    event.payload(),
                    NotificationDto.class
            );

            publisher.publishInAppNotification(
                    new EventDto(event.eventID(), notification)
            );

            repository.deleteById(event.eventID());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
