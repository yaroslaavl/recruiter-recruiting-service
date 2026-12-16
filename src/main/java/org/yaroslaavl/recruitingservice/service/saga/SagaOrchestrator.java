package org.yaroslaavl.recruitingservice.service.saga;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.yaroslaavl.eventcontract.avro.ChatCreationEvent;
import org.yaroslaavl.eventcontract.avro.ChatCreationResultEvent;
import org.yaroslaavl.recruitingservice.service.ApplicationService;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class SagaOrchestrator {

    @Value("${kafka.topics.communication}")
    private String communicationChatTopic;

    private final ApplicationService applicationService;
    private final KafkaTemplate<String, ChatCreationEvent> kafkaTemplate;

    public void publishChatCreationEvent(ChatCreationEvent event) {
        CompletableFuture<SendResult<String, ChatCreationEvent>> future = kafkaTemplate.send(communicationChatTopic, event.getChatCreationRequested().getApplicationId(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Failed to publish event {}",
                                event.getEventID(), exception);
                    } else {
                        log.info("Event {} published successfully",
                                event.getEventID());
                    }
                });
        future.orTimeout(10, TimeUnit.SECONDS).join();
    }

    @KafkaListener(topics = "${kafka.topics.chat-creation-result}")
    public void handleChatCreationResult(ChatCreationResultEvent event) {
        applicationService.completeChatCreation(UUID.fromString(event.getEventID()), event.getIsProcessed());
    }
}
