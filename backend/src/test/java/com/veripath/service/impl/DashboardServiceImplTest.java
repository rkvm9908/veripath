package com.veripath.service.impl;

import com.veripath.dto.dashboard.DashboardSummaryResponse;
import com.veripath.dto.dashboard.RecentScanResponse;
import com.veripath.entity.AppUser;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanType;
import com.veripath.repository.DetectionResultRepository;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.service.CurrentUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceImplTest {

    private static final UUID USER_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Mock
    private ScanRecordRepository scanRecordRepository;

    @Mock
    private DetectionResultRepository detectionResultRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AppUser currentUser;

    @InjectMocks
    private DashboardServiceImpl dashboardService;

    @BeforeEach
    void setUp() {
        when(currentUserService.getCurrentUser()).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn(USER_ID);
    }

    @Test
    void getDashboardSummaryReturnsZeroCountsWhenUserHasNoScans() {

        when(scanRecordRepository.countByUser_Id(USER_ID))
                .thenReturn(0L);

        when(scanRecordRepository.countByUser_IdAndScanType(
                USER_ID, ScanType.JOB_OFFER))
                .thenReturn(0L);

        when(scanRecordRepository.countByUser_IdAndScanType(
                USER_ID, ScanType.SCHOLARSHIP))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.LIKELY_SUSPICIOUS))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.POTENTIALLY_RISKY))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.NO_MAJOR_RISK_INDICATORS))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.UNABLE_TO_DETERMINE))
                .thenReturn(0L);

        when(scanRecordRepository.findRecentScansByUserId(
                USER_ID, PageRequest.of(0, 5)))
                .thenReturn(List.of());

        DashboardSummaryResponse response =
                dashboardService.getDashboardSummary();

        assertEquals(0L, response.totalScans());
        assertEquals(0L, response.jobOfferScans());
        assertEquals(0L, response.scholarshipScans());

        assertEquals(0L,
                response.riskDistribution().likelySuspicious());
        assertEquals(0L,
                response.riskDistribution().potentiallyRisky());
        assertEquals(0L,
                response.riskDistribution().noMajorRiskIndicators());
        assertEquals(0L,
                response.riskDistribution().unableToDetermine());

        assertEquals(0, response.recentScans().size());
    }

    @Test
    void getDashboardSummaryReturnsUserSpecificStatistics() {

        when(scanRecordRepository.countByUser_Id(USER_ID))
                .thenReturn(12L);

        when(scanRecordRepository.countByUser_IdAndScanType(
                USER_ID, ScanType.JOB_OFFER))
                .thenReturn(7L);

        when(scanRecordRepository.countByUser_IdAndScanType(
                USER_ID, ScanType.SCHOLARSHIP))
                .thenReturn(5L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.LIKELY_SUSPICIOUS))
                .thenReturn(2L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.POTENTIALLY_RISKY))
                .thenReturn(4L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.NO_MAJOR_RISK_INDICATORS))
                .thenReturn(5L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.UNABLE_TO_DETERMINE))
                .thenReturn(1L);

        RecentScanResponse recentScan = new RecentScanResponse(
                UUID.randomUUID(),
                ScanType.JOB_OFFER,
                com.veripath.entity.enums.ScanStatus.COMPLETED,
                Classification.POTENTIALLY_RISKY,
                new BigDecimal("72.50"),
                Instant.parse("2026-12-31T10:00:00Z")
        );

        when(scanRecordRepository.findRecentScansByUserId(
                USER_ID, PageRequest.of(0, 5)))
                .thenReturn(List.of(recentScan));

        DashboardSummaryResponse response =
                dashboardService.getDashboardSummary();

        assertEquals(12L, response.totalScans());
        assertEquals(7L, response.jobOfferScans());
        assertEquals(5L, response.scholarshipScans());

        assertEquals(2L,
                response.riskDistribution().likelySuspicious());
        assertEquals(4L,
                response.riskDistribution().potentiallyRisky());
        assertEquals(5L,
                response.riskDistribution().noMajorRiskIndicators());
        assertEquals(1L,
                response.riskDistribution().unableToDetermine());

        assertEquals(1, response.recentScans().size());
        assertEquals(recentScan, response.recentScans().get(0));

        verify(scanRecordRepository).countByUser_Id(USER_ID);
        verify(scanRecordRepository).countByUser_IdAndScanType(
                USER_ID, ScanType.JOB_OFFER);
        verify(scanRecordRepository).countByUser_IdAndScanType(
                USER_ID, ScanType.SCHOLARSHIP);
    }

    @Test
    void getDashboardSummaryUsesAuthenticatedUserIdForAllQueries() {

        when(scanRecordRepository.countByUser_Id(USER_ID))
                .thenReturn(0L);

        when(scanRecordRepository.countByUser_IdAndScanType(
                USER_ID, ScanType.JOB_OFFER))
                .thenReturn(0L);

        when(scanRecordRepository.countByUser_IdAndScanType(
                USER_ID, ScanType.SCHOLARSHIP))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.LIKELY_SUSPICIOUS))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.POTENTIALLY_RISKY))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.NO_MAJOR_RISK_INDICATORS))
                .thenReturn(0L);

        when(detectionResultRepository
                .countByScan_User_IdAndClassification(
                        USER_ID, Classification.UNABLE_TO_DETERMINE))
                .thenReturn(0L);

        when(scanRecordRepository.findRecentScansByUserId(
                USER_ID, PageRequest.of(0, 5)))
                .thenReturn(List.of());

        dashboardService.getDashboardSummary();

        verify(currentUserService).getCurrentUser();
        verify(currentUser).getId();
        verify(scanRecordRepository).findRecentScansByUserId(
                USER_ID, PageRequest.of(0, 5));
    }
}