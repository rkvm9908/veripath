package com.veripath.dto.history;

import com.veripath.entity.enums.Classification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DetectionResultDetailResponse(
        UUID resultId,
        Classification classification,
        BigDecimal riskScore,
        BigDecimal confidenceScore,
        String modelVersion,
        Instant createdAt,
        List<RiskIndicatorResponse> indicators,
        AiExplanationResponse aiExplanation
) {}