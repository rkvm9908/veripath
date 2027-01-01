package com.veripath.service.impl;

import com.veripath.dto.dashboard.DashboardSummaryResponse;
import com.veripath.dto.dashboard.RecentScanResponse;
import com.veripath.dto.dashboard.RiskDistributionResponse;
import com.veripath.entity.AppUser;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanType;
import com.veripath.repository.DetectionResultRepository;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.service.CurrentUserService;
import com.veripath.service.DashboardService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final int RECENT_SCAN_LIMIT = 5;

    private final ScanRecordRepository scanRecordRepository;
    private final DetectionResultRepository detectionResultRepository;
    private final CurrentUserService currentUserService;

    public DashboardServiceImpl(
            ScanRecordRepository scanRecordRepository,
            DetectionResultRepository detectionResultRepository,
            CurrentUserService currentUserService
    ) {
        this.scanRecordRepository = scanRecordRepository;
        this.detectionResultRepository = detectionResultRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary() {

        AppUser currentUser = currentUserService.getCurrentUser();
        UUID userId = currentUser.getId();

        long totalScans =
                scanRecordRepository.countByUser_Id(userId);

        long jobOfferScans =
                scanRecordRepository.countByUser_IdAndScanType(
                        userId,
                        ScanType.JOB_OFFER
                );

        long scholarshipScans =
                scanRecordRepository.countByUser_IdAndScanType(
                        userId,
                        ScanType.SCHOLARSHIP
                );

        RiskDistributionResponse riskDistribution =
                getRiskDistribution(userId);

        List<RecentScanResponse> recentScans =
                scanRecordRepository.findRecentScansByUserId(
                        userId,
                        PageRequest.of(0, RECENT_SCAN_LIMIT)
                );

        return new DashboardSummaryResponse(
                totalScans,
                jobOfferScans,
                scholarshipScans,
                riskDistribution,
                List.copyOf(recentScans)
        );
    }

    private RiskDistributionResponse getRiskDistribution(UUID userId) {

        long likelySuspicious =
                countByClassification(
                        userId,
                        Classification.LIKELY_SUSPICIOUS
                );

        long potentiallyRisky =
                countByClassification(
                        userId,
                        Classification.POTENTIALLY_RISKY
                );

        long noMajorRiskIndicators =
                countByClassification(
                        userId,
                        Classification.NO_MAJOR_RISK_INDICATORS
                );

        long unableToDetermine =
                countByClassification(
                        userId,
                        Classification.UNABLE_TO_DETERMINE
                );

        return new RiskDistributionResponse(
                likelySuspicious,
                potentiallyRisky,
                noMajorRiskIndicators,
                unableToDetermine
        );
    }

    private long countByClassification(
            UUID userId,
            Classification classification
    ) {
        return detectionResultRepository
                .countByScan_User_IdAndClassification(
                        userId,
                        classification
                );
    }
}