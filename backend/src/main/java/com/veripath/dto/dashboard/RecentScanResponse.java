package com.veripath.dto.dashboard;

import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record RecentScanResponse(
        UUID scanId,
        ScanType scanType,
        ScanStatus status,
        Classification classification,
        BigDecimal riskScore,
        Instant createdAt
) {
}