package com.veripath.dto.detection;

import com.veripath.dto.history.DetectionResultDetailResponse;
import com.veripath.entity.enums.ScanStatus;

import java.time.Instant;
import java.util.UUID;

public record DetectionResponse(
        UUID scanId,
        ScanStatus status,
        DetectionResultDetailResponse result,
        Instant createdAt,
        Instant completedAt
) {
}