package com.veripath.detection.model;

import java.math.BigDecimal;
import java.util.List;

public record GeminiAssessment(
        String classification,
        BigDecimal riskScore,
        List<GeminiIndicator> indicators,
        String explanation
) {

    public GeminiAssessment {
        indicators = indicators == null
                ? List.of()
                : List.copyOf(indicators);
    }
}