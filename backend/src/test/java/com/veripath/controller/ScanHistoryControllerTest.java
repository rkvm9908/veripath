package com.veripath.controller;

import com.veripath.dto.history.ScanDetailResponse;
import com.veripath.dto.history.ScanHistoryPageResponse;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.InputType;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;
import com.veripath.exception.GlobalExceptionHandler;
import com.veripath.service.ScanHistoryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ScanHistoryControllerTest {

    @Mock
    private ScanHistoryService scanHistoryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ScanHistoryController(scanHistoryService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getScanHistoryAppliesFiltersAndPagination() throws Exception {
        Instant from = Instant.parse("2026-12-01T00:00:00Z");
        Instant to = Instant.parse("2026-12-31T23:59:59Z");

        ScanHistoryPageResponse response = new ScanHistoryPageResponse(
                List.of(),
                2,
                25,
                50,
                2,
                false,
                true
        );

        when(scanHistoryService.getScanHistory(
                eq(ScanType.JOB_OFFER),
                eq(ScanStatus.COMPLETED),
                eq(Classification.POTENTIALLY_RISKY),
                eq(from),
                eq(to),
                eq("acme"),
                any(Pageable.class)
        )).thenReturn(response);

        mockMvc.perform(get("/api/v1/scans")
                        .param("scanType", "JOB_OFFER")
                        .param("status", "COMPLETED")
                        .param("classification", "POTENTIALLY_RISKY")
                        .param("from", from.toString())
                        .param("to", to.toString())
                        .param("search", "acme")
                        .param("page", "2")
                        .param("size", "25")
                        .param("sort", "createdAt,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.page").value(2))
                .andExpect(jsonPath("$.data.size").value(25))
                .andExpect(jsonPath("$.data.totalElements").value(50));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

        verify(scanHistoryService).getScanHistory(
                eq(ScanType.JOB_OFFER),
                eq(ScanStatus.COMPLETED),
                eq(Classification.POTENTIALLY_RISKY),
                eq(from),
                eq(to),
                eq("acme"),
                pageableCaptor.capture()
        );

        Pageable pageable = pageableCaptor.getValue();

        assertEquals(2, pageable.getPageNumber());
        assertEquals(25, pageable.getPageSize());
        assertEquals("createdAt", pageable.getSort().getOrderFor("createdAt").getProperty());
        assertEquals(
                org.springframework.data.domain.Sort.Direction.DESC,
                pageable.getSort().getOrderFor("createdAt").getDirection()
        );
    }

    @Test
    void getScanHistoryRejectsUnsupportedSortField() throws Exception {
        mockMvc.perform(get("/api/v1/scans")
                        .param("sort", "inputContent,asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getScanDetailsReturnsOwnedScanDetails() throws Exception {
        UUID scanId = UUID.randomUUID();

        ScanDetailResponse response = new ScanDetailResponse(
                scanId,
                ScanType.JOB_OFFER,
                InputType.TEXT,
                "Example job offer",
                null,
                ScanStatus.COMPLETED,
                Instant.parse("2026-12-30T10:00:00Z"),
                Instant.parse("2026-12-30T10:00:05Z"),
                null
        );

        when(scanHistoryService.getScanDetails(scanId)).thenReturn(response);

        mockMvc.perform(get("/api/v1/scans/{scanId}", scanId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.scanId").value(scanId.toString()))
                .andExpect(jsonPath("$.data.scanType").value("JOB_OFFER"));

        verify(scanHistoryService).getScanDetails(scanId);
    }

    @Test
    void deleteScanReturnsNoContent() throws Exception {
        UUID scanId = UUID.randomUUID();

        doNothing().when(scanHistoryService).deleteScan(scanId);

        mockMvc.perform(delete("/api/v1/scans/{scanId}", scanId))
                .andExpect(status().isNoContent());

        verify(scanHistoryService).deleteScan(scanId);
    }
}