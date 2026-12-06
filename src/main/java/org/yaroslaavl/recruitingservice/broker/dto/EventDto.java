package org.yaroslaavl.recruitingservice.broker.dto;

import java.util.UUID;

public record EventDto(
        UUID eventID,
        NotificationDto notification
) { }