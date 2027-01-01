package com.veripath.dto.history;

import com.veripath.entity.enums.RiskSeverity;

import java.util.UUID;

public record RiskIndicatorResponse(
        UUID id,
        String indicatorCode,
        String category,
        RiskSeverity severity,
        String description,
        String evidenceExcerpt
) {}