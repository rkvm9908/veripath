package com.veripath.repository;

import com.veripath.entity.ScanRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ScanRecordRepository extends JpaRepository<ScanRecord, UUID> {

    Page<ScanRecord> findByUser_IdOrderByCreatedAtDesc(
            UUID userId,
            Pageable pageable
    );

    long countByUser_Id(UUID userId);

    Optional<ScanRecord> findByIdAndUser_Id(UUID id, UUID userId);
}