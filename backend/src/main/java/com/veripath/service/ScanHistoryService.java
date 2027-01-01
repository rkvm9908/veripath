package com.veripath.service;

import com.veripath.dto.history.ScanDetailResponse;
import com.veripath.dto.history.ScanHistoryPageResponse;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Pageable;

public interface ScanHistoryService {

    ScanHistoryPageResponse getScanHistory(
            ScanType scanType,
            ScanStatus status,
            Classification classification,
            Instant fromDate,
            Instant toDate,
            String search,
            Pageable pageable
    );

    ScanDetailResponse getScanDetails(UUID scanId);

    void deleteScan(UUID scanId);
}