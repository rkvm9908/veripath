package com.veripath.repository;

import com.veripath.entity.AiExplanation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AiExplanationRepository
        extends JpaRepository<AiExplanation, UUID> {

    Optional<AiExplanation> findByDetectionResult_Id(UUID detectionResultId);
}