package com.assessment.management.dto;

public record AiSummaryResponse(
        Long assessmentId,
        Integer score,
        String resultStatus,
        String summary
) {
}
