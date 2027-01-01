package com.veripath.dto.dashboard;

public record RiskDistributionResponse(
        long likelySuspicious,
        long potentiallyRisky,
        long noMajorRiskIndicators,
        long unableToDetermine
) {
}