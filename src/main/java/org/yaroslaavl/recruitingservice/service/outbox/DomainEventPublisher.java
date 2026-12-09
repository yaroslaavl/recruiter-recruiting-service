package org.yaroslaavl.recruitingservice.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yaroslaavl.recruitingservice.broker.dto.ChatCreationRequested;
import org.yaroslaavl.recruitingservice.broker.dto.NotificationDto;
import org.yaroslaavl.recruitingservice.database.entity.Outbox;
import org.yaroslaavl.recruitingservice.database.entity.enums.OutboxEventType;
import org.yaroslaavl.recruitingservice.database.repository.OutboxRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    public void saveNotificationEvent(NotificationDto notification) {
        try {
            repository.save(Outbox.builder()
                    .eventType(OutboxEventType.NOTIFICATION)
                    .payload(objectMapper.writeValueAsString(notification))
                    .attemptCount(1)
                    .build());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveChatCreationEvent(ChatCreationRequested event) {
        try {
            repository.save(Outbox.builder()
                    .id(event.applicationId())
                    .eventType(OutboxEventType.COMMUNICATION)
                    .payload(objectMapper.writeValueAsString(event))
                    .attemptCount(1)
                    .build());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public record OutboxEvent(
            @NotNull UUID eventID,
            @NotNull String payload
    ){}
}
