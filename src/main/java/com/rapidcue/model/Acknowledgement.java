package com.rapidcue.model;

import java.time.OffsetDateTime;

public record Acknowledgement(
        String submitterId,
        String fileName,
        ProcessingStatus status,
        String message,
        OffsetDateTime processedAt
) {
}
