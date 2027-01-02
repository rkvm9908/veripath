package com.veripath.controller;

import com.veripath.dto.ApiSuccessResponse;
import com.veripath.dto.detection.DetectionRequest;
import com.veripath.dto.detection.DetectionResponse;
import com.veripath.detection.DetectionService;
import com.veripath.entity.enums.ScanType;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/detections")
public class DetectionController {

    private final DetectionService detectionService;

    public DetectionController(
            DetectionService detectionService
    ) {
        this.detectionService = detectionService;
    }

    @PostMapping("/jobs")
    public ResponseEntity<ApiSuccessResponse<DetectionResponse>> analyzeJob(
            @Valid @RequestBody DetectionRequest request
    ) {

        DetectionResponse response =
                detectionService.analyze(
                        ScanType.JOB_OFFER,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiSuccessResponse.of(response));
    }

    @PostMapping("/scholarships")
    public ResponseEntity<ApiSuccessResponse<DetectionResponse>> analyzeScholarship(
            @Valid @RequestBody DetectionRequest request
    ) {

        DetectionResponse response =
                detectionService.analyze(
                        ScanType.SCHOLARSHIP,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiSuccessResponse.of(response));
    }
}