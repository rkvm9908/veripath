package com.veripath.repository;

import com.veripath.entity.DetectionResult;
import com.veripath.entity.enums.Classification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DetectionResultRepository
        extends JpaRepository<DetectionResult, UUID> {

    Optional<DetectionResult> findByScan_Id(UUID scanId);

    long countByScan_User_IdAndClassification(
            UUID userId,
            Classification classification
    );
}