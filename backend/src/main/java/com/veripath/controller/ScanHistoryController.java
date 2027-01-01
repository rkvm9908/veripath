package com.veripath.controller;

import com.veripath.dto.ApiSuccessResponse;
import com.veripath.dto.history.ScanDetailResponse;
import com.veripath.dto.history.ScanHistoryPageResponse;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;
import com.veripath.service.ScanHistoryService;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@Validated
@RequestMapping("/api/v1/scans")
public class ScanHistoryController {

    private final ScanHistoryService scanHistoryService;

    public ScanHistoryController(ScanHistoryService scanHistoryService) {
        this.scanHistoryService = scanHistoryService;
    }

    @GetMapping
    public ResponseEntity<ApiSuccessResponse<ScanHistoryPageResponse>> getScanHistory(
            @RequestParam(required = false) ScanType scanType,
            @RequestParam(required = false) ScanStatus status,
            @RequestParam(required = false) Classification classification,
            @RequestParam(name = "from", required = false) Instant fromDate,
            @RequestParam(name = "to", required = false) Instant toDate,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page cannot be negative.") int page,
            @RequestParam(defaultValue = "10") @Positive(message = "Size must be positive.") int size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {

        Pageable pageable = PageRequest.of(page, size, parseSort(sort));

        ScanHistoryPageResponse response = scanHistoryService.getScanHistory(
                scanType,
                status,
                classification,
                fromDate,
                toDate,
                search,
                pageable
        );

        return ResponseEntity.ok(ApiSuccessResponse.of(response));
    }

    @GetMapping("/{scanId}")
    public ResponseEntity<ApiSuccessResponse<ScanDetailResponse>> getScanDetails(
            @PathVariable UUID scanId) {

        ScanDetailResponse response = scanHistoryService.getScanDetails(scanId);

        return ResponseEntity.ok(ApiSuccessResponse.of(response));
    }

    @DeleteMapping("/{scanId}")
    public ResponseEntity<Void> deleteScan(@PathVariable UUID scanId) {
        scanHistoryService.deleteScan(scanId);

        return ResponseEntity.noContent().build();
    }

    private Sort parseSort(String sortParameter) {
        if (sortParameter == null || sortParameter.isBlank()) {
            throw new ResponseStatusException(BAD_REQUEST, "A valid sort parameter is required.");
        }

        String[] parts = sortParameter.split(",", -1);

        if (parts.length != 2 || !"createdAt".equals(parts[0].trim())) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Only createdAt sorting is supported."
            );
        }

        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(parts[1].trim());
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Sort direction must be asc or desc."
            );
        }

        return Sort.by(direction, "createdAt");
    }
}