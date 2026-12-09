package org.yaroslaavl.recruitingservice.broker.dto;

import java.util.UUID;

public record ChatCreationRequested(
        UUID applicationId,
        String candidateId,
        String recruiterId,
        String fullName
) { }
