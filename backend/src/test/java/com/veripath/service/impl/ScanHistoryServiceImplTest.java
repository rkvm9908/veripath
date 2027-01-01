package com.veripath.service.impl;

import com.veripath.dto.history.ScanHistoryItemResponse;
import com.veripath.entity.AppUser;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.InputType;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;
import com.veripath.repository.AiExplanationRepository;
import com.veripath.repository.DetectionResultRepository;
import com.veripath.repository.RiskIndicatorRepository;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.service.CurrentUserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScanHistoryServiceImplTest {

    private static final UUID USER_ID =
            UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    private static final UUID SCAN_ID =
            UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Mock
    private ScanRecordRepository scanRecordRepository;

    @Mock
    private DetectionResultRepository detectionResultRepository;

    @Mock
    private RiskIndicatorRepository riskIndicatorRepository;

    @Mock
    private AiExplanationRepository aiExplanationRepository;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private AppUser currentUser;

    @InjectMocks
    private ScanHistoryServiceImpl scanHistoryService;

    @Test
    void getScanHistoryReturnsUserScopedPaginatedResults() {

        when(currentUserService.getCurrentUser()).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn(USER_ID);

        ScanHistoryItemResponse item = new ScanHistoryItemResponse(
                SCAN_ID,
                ScanType.JOB_OFFER,
                InputType.TEXT,
                ScanStatus.COMPLETED,
                Classification.POTENTIALLY_RISKY,
                null,
                Instant.parse("2026-12-31T10:00:00Z"),
                Instant.parse("2026-12-31T10:00:05Z")
        );

        PageRequest pageable = PageRequest.of(0, 10);

        when(scanRecordRepository.findHistoryByFilters(
                USER_ID,
                ScanType.JOB_OFFER,
                null,
                null,
                null,
                null,
                "internship",
                pageable
        )).thenReturn(new PageImpl<>(List.of(item), pageable, 1));

        var response = scanHistoryService.getScanHistory(
                ScanType.JOB_OFFER,
                null,
                null,
                null,
                null,
                " internship ",
                pageable
        );

        assertEquals(1, response.totalElements());
        assertEquals(1, response.items().size());
        assertEquals(SCAN_ID, response.items().getFirst().scanId());
        assertFalse(response.hasNext());

        verify(scanRecordRepository).findHistoryByFilters(
                USER_ID,
                ScanType.JOB_OFFER,
                null,
                null,
                null,
                null,
                "internship",
                pageable
        );
    }

    @Test
    void getScanDetailsReturnsNotFoundForAnotherUsersScan() {

        when(currentUserService.getCurrentUser()).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn(USER_ID);

        when(scanRecordRepository.findByIdAndUser_Id(SCAN_ID, USER_ID))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scanHistoryService.getScanDetails(SCAN_ID)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(detectionResultRepository, never()).findByScan_Id(any());
    }

    @Test
    void deleteScanDeletesOnlyOwnedScan() {

        when(currentUserService.getCurrentUser()).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn(USER_ID);

        ScanRecord scan = mock(ScanRecord.class);

        when(scanRecordRepository.findByIdAndUser_Id(SCAN_ID, USER_ID))
                .thenReturn(Optional.of(scan));

        scanHistoryService.deleteScan(SCAN_ID);

        verify(scanRecordRepository).delete(scan);
    }

    @Test
    void deleteScanRejectsScanNotOwnedByCurrentUser() {

        when(currentUserService.getCurrentUser()).thenReturn(currentUser);
        when(currentUser.getId()).thenReturn(USER_ID);

        when(scanRecordRepository.findByIdAndUser_Id(SCAN_ID, USER_ID))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scanHistoryService.deleteScan(SCAN_ID)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(scanRecordRepository, never()).delete(any());
    }

    @Test
    void getScanHistoryRejectsInvalidDateRange() {

        Instant from = Instant.parse("2027-01-02T00:00:00Z");
        Instant to = Instant.parse("2027-01-01T00:00:00Z");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> scanHistoryService.getScanHistory(
                        null,
                        null,
                        null,
                        from,
                        to,
                        null,
                        PageRequest.of(0, 10)
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(currentUserService, never()).getCurrentUser();

        verify(scanRecordRepository, never()).findHistoryByFilters(
                any(), any(), any(), any(), any(), any(), any(), any()
        );
    }
}
