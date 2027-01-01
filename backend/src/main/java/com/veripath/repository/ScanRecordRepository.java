package com.veripath.repository;

import com.veripath.dto.dashboard.RecentScanResponse;
import com.veripath.dto.history.ScanHistoryItemResponse;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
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

    @Query(
            value = """
                    SELECT new com.veripath.dto.history.ScanHistoryItemResponse(
                        scan.id,
                        scan.scanType,
                        scan.inputType,
                        scan.status,
                        result.classification,
                        result.riskScore,
                        scan.createdAt,
                        scan.completedAt
                    )
                    FROM ScanRecord scan
                    LEFT JOIN DetectionResult result ON result.scan.id = scan.id
                    WHERE scan.user.id = :userId
                    AND (:scanType IS NULL OR scan.scanType = :scanType)
                    AND (:status IS NULL OR scan.status = :status)
                    AND (
                        :classification IS NULL
                        OR result.classification = :classification
                    )
                    AND (:fromDate IS NULL OR scan.createdAt >= :fromDate)
                    AND (:toDate IS NULL OR scan.createdAt <= :toDate)
                    AND (
                        :search IS NULL
                        OR LOWER(COALESCE(scan.inputContent, ''))
                            LIKE LOWER(CONCAT('%', :search, '%'))
                        OR LOWER(COALESCE(scan.sourceUrl, ''))
                            LIKE LOWER(CONCAT('%', :search, '%'))
                    )
                    """,
            countQuery = """
                    SELECT COUNT(scan)
                    FROM ScanRecord scan
                    LEFT JOIN DetectionResult result ON result.scan.id = scan.id
                    WHERE scan.user.id = :userId
                    AND (:scanType IS NULL OR scan.scanType = :scanType)
                    AND (:status IS NULL OR scan.status = :status)
                    AND (
                        :classification IS NULL
                        OR result.classification = :classification
                    )
                    AND (:fromDate IS NULL OR scan.createdAt >= :fromDate)
                    AND (:toDate IS NULL OR scan.createdAt <= :toDate)
                    AND (
                        :search IS NULL
                        OR LOWER(COALESCE(scan.inputContent, ''))
                            LIKE LOWER(CONCAT('%', :search, '%'))
                        OR LOWER(COALESCE(scan.sourceUrl, ''))
                            LIKE LOWER(CONCAT('%', :search, '%'))
                    )
                    """
    )
    Page<ScanHistoryItemResponse> findHistoryByFilters(
            @Param("userId") UUID userId,
            @Param("scanType") ScanType scanType,
            @Param("status") ScanStatus status,
            @Param("classification") Classification classification,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            @Param("search") String search,
            Pageable pageable
    );
}