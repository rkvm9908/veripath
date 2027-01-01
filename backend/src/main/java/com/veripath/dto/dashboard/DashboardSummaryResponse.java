package com.veripath.dto.dashboard;

import java.util.List;

public record DashboardSummaryResponse(
        long totalScans,
        long jobOfferScans,
        long scholarshipScans,
        RiskDistributionResponse riskDistribution,
        List<RecentScanResponse> recentScans
) {
}