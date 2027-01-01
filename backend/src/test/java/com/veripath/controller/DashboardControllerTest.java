package com.veripath.controller;

import com.veripath.dto.dashboard.DashboardSummaryResponse;
import com.veripath.dto.dashboard.RiskDistributionResponse;
import com.veripath.service.DashboardService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new DashboardController(dashboardService))
                .build();
    }

    @Test
    void getDashboardSummaryReturnsSummary() throws Exception {
        DashboardSummaryResponse summary = new DashboardSummaryResponse(
                10,
                6,
                4,
                new RiskDistributionResponse(2, 3, 4, 1),
                List.of()
        );

        when(dashboardService.getDashboardSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/v1/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalScans").value(10))
                .andExpect(jsonPath("$.data.jobOfferScans").value(6))
                .andExpect(jsonPath("$.data.scholarshipScans").value(4))
                .andExpect(jsonPath("$.data.riskDistribution.likelySuspicious").value(2));

        verify(dashboardService).getDashboardSummary();
    }
}