package org.yaroslaavl.recruitingservice.util;

import lombok.experimental.UtilityClass;
import org.yaroslaavl.eventcontract.avro.Notification;

import java.util.Map;

@UtilityClass
public class NotificationStore {

    public static Notification inAppNotification(String userId, String targetUserId, String entityId, String entityType, Map<String, String> properties) {
        return Notification.newBuilder()
                .setUserId(userId)
                .setTargetUserId(targetUserId)
                .setEntityId(entityId)
                .setEntityType(entityType)
                .setNotificationType("DASHBOARD_APP")
                .setContentVariables(properties)
                .build();
    }
}
