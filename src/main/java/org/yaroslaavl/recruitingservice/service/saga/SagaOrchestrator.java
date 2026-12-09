package org.yaroslaavl.recruitingservice.service.saga;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.yaroslaavl.recruitingservice.broker.dto.ChatCreationEventDto;
import org.yaroslaavl.recruitingservice.broker.dto.ChatCreationRequested;
import org.yaroslaavl.recruitingservice.broker.dto.ChatCreationResultEventDto;
import org.yaroslaavl.recruitingservice.broker.dto.NotificationEventDto;
import org.yaroslaavl.recruitingservice.service.ApplicationService;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaOrchestrator {

    @Value("${kafka.topics.communication}")
    private String communicationChatTopic;

    private final ApplicationService applicationService;
    private final KafkaTemplate<String, ChatCreationEventDto> kafkaTemplate;

    public void publishChatCreationEvent(ChatCreationEventDto event) {
        CompletableFuture<SendResult<String, ChatCreationEventDto>> future = kafkaTemplate.send(communicationChatTopic, String.valueOf(event.eventID()), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish event {}",
                                event.eventID(), exception);
                    } else {
                        log.info("Event {} published successfully",
                                event.eventID());
                    }
                });
        future.orTimeout(10, TimeUnit.SECONDS).join();
    }

    @KafkaListener(topics = "${kafka.topics.chat-creation-result}")
    public void handleChatCreationResult(ChatCreationResultEventDto event) {
        applicationService.completeChatCreation(event.eventID(), event.isProcessed());
    }
}
