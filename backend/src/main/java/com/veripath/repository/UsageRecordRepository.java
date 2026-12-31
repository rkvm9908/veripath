package com.veripath.repository;

import com.veripath.entity.UsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UsageRecordRepository
        extends JpaRepository<UsageRecord, UUID> {

    List<UsageRecord> findByUser_IdAndRecordedAtBetween(
            UUID userId,
            Instant start,
            Instant end
    );
}