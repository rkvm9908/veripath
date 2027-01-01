package com.veripath.dto.history;

import java.util.List;

public record ScanHistoryPageResponse(
        List<ScanHistoryItemResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious
) {}