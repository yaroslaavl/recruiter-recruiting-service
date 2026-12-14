package org.yaroslaavl.recruitingservice.service.outbox;

import app.eventcontract.util.AvroRecordFields;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.yaroslaavl.eventcontract.avro.ChatCreationRequested;
import org.yaroslaavl.eventcontract.avro.Notification;
import org.yaroslaavl.recruitingservice.database.entity.Outbox;
import org.yaroslaavl.recruitingservice.database.entity.enums.OutboxEventType;
import org.yaroslaavl.recruitingservice.database.repository.OutboxRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DomainEventPublisher {

    private final OutboxRepository repository;
    private final ObjectMapper objectMapper;

    public void saveNotificationEvent(Notification notification) {
        try {
            repository.save(Outbox.builder()
                    .eventType(OutboxEventType.NOTIFICATION)
                    .payload(objectMapper.writeValueAsString(AvroRecordFields.fromAvroRecordtoMap(notification)))
                    .attemptCount(1)
                    .build());
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveChatCreationEvent(ChatCreationRequested event) {
        try {
            repository.save(Outbox.builder()
                    .id(UUID.fromString(event.getApplicationId()))
                    .eventType(OutboxEventType.COMMUNICATION)
                    .payload(objectMapper.writeValueAsString(AvroRecordFields.fromAvroRecordtoMap(event)))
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
