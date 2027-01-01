package com.veripath.dto.history;

import com.veripath.entity.enums.InputType;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;

import java.time.Instant;
import java.util.UUID;

public record ScanDetailResponse(
        UUID scanId,
        ScanType scanType,
        InputType inputType,
        String inputContent,
        String sourceUrl,
        ScanStatus status,
        Instant createdAt,
        Instant completedAt,
        DetectionResultDetailResponse result
) {}