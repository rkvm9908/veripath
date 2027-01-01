package com.veripath.repository;

import com.veripath.dto.dashboard.RecentScanResponse;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.enums.ScanType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScanRecordRepository extends JpaRepository<ScanRecord, UUID> {

    Page<ScanRecord> findByUser_IdOrderByCreatedAtDesc(
            UUID userId,
            Pageable pageable
    );

    long countByUser_Id(UUID userId);

    long countByUser_IdAndScanType(UUID userId, ScanType scanType);

    Optional<ScanRecord> findByIdAndUser_Id(UUID id, UUID userId);

    @Query("""
            SELECT new com.veripath.dto.dashboard.RecentScanResponse(
                scan.id,
                scan.scanType,
                scan.status,
                result.classification,
                result.riskScore,
                scan.createdAt
            )
            FROM ScanRecord scan
            LEFT JOIN DetectionResult result ON result.scan.id = scan.id
            WHERE scan.user.id = :userId
            ORDER BY scan.createdAt DESC
            """)
    List<RecentScanResponse> findRecentScansByUserId(
            @Param("userId") UUID userId,
            Pageable pageable
    );
}