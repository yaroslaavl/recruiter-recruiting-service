package org.yaroslaavl.recruitingservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.yaroslaavl.recruitingservice.broker.dto.NotificationEventDto;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecruitingAppNotificationEventPublisher {

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    private final KafkaTemplate<String, NotificationEventDto> notificationKafkaTemplate;

    public void publishInAppNotificationEvent(NotificationEventDto event) {
        CompletableFuture<SendResult<String, NotificationEventDto>> future = notificationKafkaTemplate.send(notificationTopic, event.notification().targetUserId(), event)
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
}
