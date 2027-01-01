package com.veripath.dto.history;

import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.InputType;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ScanHistoryItemResponse(
        UUID scanId,
        ScanType scanType,
        InputType inputType,
        ScanStatus status,
        Classification classification,
        BigDecimal riskScore,
        Instant createdAt,
        Instant completedAt
) {}