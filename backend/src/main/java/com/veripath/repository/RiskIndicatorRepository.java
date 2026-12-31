package com.veripath.repository;

import com.veripath.entity.RiskIndicator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RiskIndicatorRepository
        extends JpaRepository<RiskIndicator, UUID> {

    List<RiskIndicator> findByDetectionResult_Id(UUID detectionResultId);
}