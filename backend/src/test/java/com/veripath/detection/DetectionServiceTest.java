
package com.veripath.detection;

import com.veripath.config.GeminiProperties;
import com.veripath.dto.detection.DetectionRequest;
import com.veripath.dto.history.DetectionResultDetailResponse;
import com.veripath.entity.AppUser;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.enums.InputType;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;
import com.veripath.provider.gemini.GeminiClient;
import com.veripath.provider.gemini.GeminiProviderException;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.service.CurrentUserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DetectionServiceTest {

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private ScanRecordRepository scanRecordRepository;

    @Mock
    private GeminiClient geminiClient;

    @Mock
    private GeminiRequestFactory requestFactory;

    @Mock
    private GeminiResponseParser responseParser;

    @Mock
    private DetectionOutputValidator outputValidator;

    @Mock
    private DetectionPersistenceService persistenceService;

    @Mock
    private DetectionRateLimiter rateLimiter;

    private GeminiProperties geminiProperties;

    private DetectionService detectionService;

    private final UUID userId = UUID.randomUUID();
    private final UUID scanId = UUID.randomUUID();

    private AppUser user;
    private ScanRecord savedScan;

    @BeforeEach
    void setUp() {

        geminiProperties = new GeminiProperties();
        geminiProperties.setModel("gemini-test");
        geminiProperties.setMaxInputCharacters(12000);

        detectionService = new DetectionService(
                currentUserService,
                scanRecordRepository,
                geminiClient,
                requestFactory,
                responseParser,
                outputValidator,
                persistenceService,
                rateLimiter,
                geminiProperties
        );

        user = mock(AppUser.class);
        when(user.getId()).thenReturn(userId);

        savedScan = mock(ScanRecord.class);

        when(savedScan.getId()).thenReturn(scanId);
        when(savedScan.getCreatedAt()).thenReturn(Instant.now());
        when(savedScan.getUser()).thenReturn(user);
        when(savedScan.getInputContent())
                .thenReturn("Synthetic job offer content");

        when(currentUserService.getCurrentUser()).thenReturn(user);
        when(rateLimiter.allow(userId)).thenReturn(true);

        when(scanRecordRepository.save(any(ScanRecord.class)))
                .thenReturn(savedScan);
    }

    @Test
    void shouldCompleteJobDetectionSuccessfully() {

        Map<String, Object> providerRequest = Map.of(
                "test", "request"
        );

        Map<String, Object> providerResponse = Map.of(
                "test", "response"
        );

        var assessment = new com.veripath.detection.model.GeminiAssessment(
                "NO_MAJOR_RISK_INDICATORS",
                new BigDecimal("10"),
                List.of(),
                "No major risk indicators were identified."
        );

        DetectionResultDetailResponse result =
                mock(DetectionResultDetailResponse.class);

        when(requestFactory.create(
                ScanType.JOB_OFFER,
                savedScan.getInputContent()
        )).thenReturn(providerRequest);

        when(geminiClient.generateContent(providerRequest))
                .thenReturn(providerResponse);

        when(responseParser.parse(providerResponse))
                .thenReturn(assessment);

        when(persistenceService.complete(
                savedScan,
                assessment,
                "gemini-test"
        )).thenReturn(result);

        var response = detectionService.analyze(
                ScanType.JOB_OFFER,
                new DetectionRequest(
                        InputType.TEXT,
                        "Synthetic job offer content"
                )
        );

        assertEquals(scanId, response.scanId());
        assertEquals(ScanStatus.COMPLETED, response.status());
        assertSame(result, response.result());

        verify(outputValidator).validate(
                assessment,
                savedScan.getInputContent()
        );

        verify(persistenceService).complete(
                savedScan,
                assessment,
                "gemini-test"
        );

        verify(persistenceService, never()).markFailed(any());
    }

    @Test
    void shouldMarkScanFailedWhenProviderFails() {

        when(requestFactory.create(
                ScanType.JOB_OFFER,
                savedScan.getInputContent()
        )).thenReturn(Map.of("test", "request"));

        when(geminiClient.generateContent(anyMap()))
                .thenThrow(
                        new GeminiProviderException(
                                GeminiProviderException.Reason.PROVIDER_UNAVAILABLE,
                                "Provider unavailable"
                        )
                );

        assertThrows(
                ResponseStatusException.class,
                () -> detectionService.analyze(
                        ScanType.JOB_OFFER,
                        new DetectionRequest(
                                InputType.TEXT,
                                "Synthetic job offer content"
                        )
                )
        );

        verify(persistenceService).markFailed(savedScan);

        verify(persistenceService, never())
                .complete(any(), any(), anyString());
    }

    @Test
    void shouldRejectUrlInput() {

        assertThrows(
                ResponseStatusException.class,
                () -> detectionService.analyze(
                        ScanType.JOB_OFFER,
                        new DetectionRequest(
                                InputType.URL,
                                "https://example.com/job"
                        )
                )
        );

        verify(scanRecordRepository, never()).save(any());

        verifyNoInteractions(geminiClient);
    }

    @Test
    void shouldRejectBlankContent() {

        assertThrows(
                ResponseStatusException.class,
                () -> detectionService.analyze(
                        ScanType.SCHOLARSHIP,
                        new DetectionRequest(
                                InputType.TEXT,
                                " "
                        )
                )
        );

        verify(scanRecordRepository, never()).save(any());
    }

    @Test
    void shouldRejectRequestsWhenRateLimitIsExceeded() {

        when(rateLimiter.allow(userId)).thenReturn(false);

        assertThrows(
                ResponseStatusException.class,
                () -> detectionService.analyze(
                        ScanType.JOB_OFFER,
                        new DetectionRequest(
                                InputType.TEXT,
                                "Synthetic job offer content"
                        )
                )
        );

        verify(scanRecordRepository, never()).save(any());

        verifyNoInteractions(geminiClient);
    }
}
