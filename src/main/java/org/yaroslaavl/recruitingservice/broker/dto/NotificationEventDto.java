package org.yaroslaavl.recruitingservice.broker.dto;

import java.util.UUID;

public record NotificationEventDto(
        UUID eventID,
        NotificationDto notification
) { }