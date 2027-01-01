package com.veripath.service.impl;

import com.veripath.dto.history.*;
import com.veripath.entity.AiExplanation;
import com.veripath.entity.DetectionResult;
import com.veripath.entity.RiskIndicator;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;
import com.veripath.repository.AiExplanationRepository;
import com.veripath.repository.DetectionResultRepository;
import com.veripath.repository.RiskIndicatorRepository;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.service.CurrentUserService;
import com.veripath.service.ScanHistoryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ScanHistoryServiceImpl implements ScanHistoryService {

    private final ScanRecordRepository scanRecordRepository;
    private final DetectionResultRepository detectionResultRepository;
    private final RiskIndicatorRepository riskIndicatorRepository;
    private final AiExplanationRepository aiExplanationRepository;
    private final CurrentUserService currentUserService;

    public ScanHistoryServiceImpl(
            ScanRecordRepository scanRecordRepository,
            DetectionResultRepository detectionResultRepository,
            RiskIndicatorRepository riskIndicatorRepository,
            AiExplanationRepository aiExplanationRepository,
            CurrentUserService currentUserService
    ) {
        this.scanRecordRepository = scanRecordRepository;
        this.detectionResultRepository = detectionResultRepository;
        this.riskIndicatorRepository = riskIndicatorRepository;
        this.aiExplanationRepository = aiExplanationRepository;
        this.currentUserService = currentUserService;
    }

    @Override
    @Transactional(readOnly = true)
    public ScanHistoryPageResponse getScanHistory(
            ScanType scanType,
            ScanStatus status,
            Classification classification,
            Instant fromDate,
            Instant toDate,
            String search,
            Pageable pageable
    ) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The from date must not be after the to date."
            );
        }

        if (pageable == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Pagination information is required."
            );
        }

        UUID userId = currentUserService.getCurrentUser().getId();

        String normalizedSearch =
                search == null || search.isBlank() ? null : search.trim();

        Page<ScanHistoryItemResponse> result =
                scanRecordRepository.findHistoryByFilters(
                        userId,
                        scanType,
                        status,
                        classification,
                        fromDate,
                        toDate,
                        normalizedSearch,
                        pageable
                );

        return new ScanHistoryPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ScanDetailResponse getScanDetails(UUID scanId) {

        if (scanId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scan ID is required."
            );
        }

        UUID userId = currentUserService.getCurrentUser().getId();

        ScanRecord scan = scanRecordRepository
                .findByIdAndUser_Id(scanId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scan record not found."
                ));

        DetectionResultDetailResponse resultResponse =
                detectionResultRepository.findByScan_Id(scan.getId())
                        .map(this::mapDetectionResult)
                        .orElse(null);

        return new ScanDetailResponse(
                scan.getId(),
                scan.getScanType(),
                scan.getInputType(),
                scan.getInputContent(),
                scan.getSourceUrl(),
                scan.getStatus(),
                scan.getCreatedAt(),
                scan.getCompletedAt(),
                resultResponse
        );
    }

    @Override
    @Transactional
    public void deleteScan(UUID scanId) {

        if (scanId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scan ID is required."
            );
        }

        UUID userId = currentUserService.getCurrentUser().getId();

        ScanRecord scan = scanRecordRepository
                .findByIdAndUser_Id(scanId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Scan record not found."
                ));

        // Database foreign-key cascade removes dependent result records.
        scanRecordRepository.delete(scan);
    }

    private DetectionResultDetailResponse mapDetectionResult(
            DetectionResult result
    ) {
        List<RiskIndicatorResponse> indicators =
                riskIndicatorRepository
                        .findByDetectionResult_Id(result.getId())
                        .stream()
                        .map(this::mapRiskIndicator)
                        .toList();

        AiExplanationResponse explanation =
                aiExplanationRepository
                        .findByDetectionResult_Id(result.getId())
                        .map(this::mapAiExplanation)
                        .orElse(null);

        return new DetectionResultDetailResponse(
                result.getId(),
                result.getClassification(),
                result.getRiskScore(),
                result.getConfidenceScore(),
                result.getModelVersion(),
                result.getCreatedAt(),
                indicators,
                explanation
        );
    }

    private RiskIndicatorResponse mapRiskIndicator(RiskIndicator indicator) {
        return new RiskIndicatorResponse(
                indicator.getId(),
                indicator.getIndicatorCode(),
                indicator.getCategory(),
                indicator.getSeverity(),
                indicator.getDescription(),
                indicator.getEvidenceExcerpt()
        );
    }

    private AiExplanationResponse mapAiExplanation(AiExplanation explanation) {
        return new AiExplanationResponse(
                explanation.getId(),
                explanation.getExplanation(),
                explanation.getProvider(),
                explanation.getModelName(),
                explanation.getCreatedAt()
        );
    }
}