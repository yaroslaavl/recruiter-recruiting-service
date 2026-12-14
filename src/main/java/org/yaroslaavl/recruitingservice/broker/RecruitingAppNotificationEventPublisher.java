package org.yaroslaavl.recruitingservice.broker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.yaroslaavl.eventcontract.avro.NotificationEvent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RecruitingAppNotificationEventPublisher {

    @Value("${kafka.topics.notification}")
    private String notificationTopic;

    private final KafkaTemplate<String, NotificationEvent> notificationKafkaTemplate;

    public void publishInAppNotificationEvent(NotificationEvent event) {
        CompletableFuture<SendResult<String, NotificationEvent>> future = notificationKafkaTemplate.send(notificationTopic, event.getNotification().getTargetUserId(), event)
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
}
