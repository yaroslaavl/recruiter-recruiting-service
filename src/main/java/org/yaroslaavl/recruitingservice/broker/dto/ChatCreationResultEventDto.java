package org.yaroslaavl.recruitingservice.broker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record ChatCreationResultEventDto(
        UUID eventID,
        @JsonProperty("isProcessed") boolean isProcessed
) { }