package org.yaroslaavl.recruitingservice.broker.dto;

import java.util.UUID;

public record ChatCreationEventDto(
        UUID eventID,
        ChatCreationRequested chatCreationRequested
) { }