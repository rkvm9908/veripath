package com.veripath.detection;

import com.veripath.config.GeminiProperties;
import com.veripath.dto.detection.DetectionRequest;
import com.veripath.dto.detection.DetectionResponse;
import com.veripath.dto.history.DetectionResultDetailResponse;
import com.veripath.detection.model.GeminiAssessment;
import com.veripath.entity.AppUser;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.enums.InputType;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.ScanType;
import com.veripath.provider.gemini.GeminiClient;
import com.veripath.provider.gemini.GeminiProviderException;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.service.CurrentUserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class DetectionService {

    private static final Logger log =
            LoggerFactory.getLogger(DetectionService.class);

    private final CurrentUserService currentUserService;
    private final ScanRecordRepository scanRecordRepository;
    private final GeminiClient geminiClient;
    private final GeminiRequestFactory requestFactory;
    private final GeminiResponseParser responseParser;
    private final DetectionOutputValidator outputValidator;
    private final DetectionPersistenceService persistenceService;
    private final DetectionRateLimiter rateLimiter;
    private final GeminiProperties geminiProperties;

    public DetectionService(
            CurrentUserService currentUserService,
            ScanRecordRepository scanRecordRepository,
            GeminiClient geminiClient,
            GeminiRequestFactory requestFactory,
            GeminiResponseParser responseParser,
            DetectionOutputValidator outputValidator,
            DetectionPersistenceService persistenceService,
            DetectionRateLimiter rateLimiter,
            GeminiProperties geminiProperties
    ) {
        this.currentUserService = currentUserService;
        this.scanRecordRepository = scanRecordRepository;
        this.geminiClient = geminiClient;
        this.requestFactory = requestFactory;
        this.responseParser = responseParser;
        this.outputValidator = outputValidator;
        this.persistenceService = persistenceService;
        this.rateLimiter = rateLimiter;
        this.geminiProperties = geminiProperties;
    }

    public DetectionResponse analyze(
            ScanType scanType,
            DetectionRequest request
    ) {

        validateRequest(scanType, request);

        AppUser user = currentUserService.getCurrentUser();

        if (!rateLimiter.allow(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Detection request limit exceeded. Please try again later."
            );
        }

        ScanRecord scan = new ScanRecord();

        scan.setUser(user);
        scan.setScanType(scanType);
        scan.setInputType(InputType.TEXT);
        scan.setInputContent(request.content().trim());
        scan.setStatus(ScanStatus.PENDING);

        ScanRecord savedScan =
                scanRecordRepository.save(scan);

        try {

            Map<String, Object> providerRequest =
                    requestFactory.create(
                            scanType,
                            savedScan.getInputContent()
                    );

            Map<String, Object> providerResponse =
                    geminiClient.generateContent(providerRequest);

            GeminiAssessment assessment =
                    responseParser.parse(providerResponse);

            outputValidator.validate(
                    assessment,
                    savedScan.getInputContent()
            );

            DetectionResultDetailResponse result =
                    persistenceService.complete(
                            savedScan,
                            assessment,
                            geminiProperties.getModel()
                    );

            return new DetectionResponse(
                    savedScan.getId(),
                    ScanStatus.COMPLETED,
                    result,
                    savedScan.getCreatedAt(),
                    savedScan.getCompletedAt()
            );

        } catch (GeminiProviderException exception) {

            markFailedSafely(savedScan);

            throw mapProviderException(exception);

        } catch (RuntimeException exception) {

            markFailedSafely(savedScan);

            log.error(
                    "Detection processing failed for scan {}",
                    savedScan.getId(),
                    exception
            );

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The detection service could not complete this request."
            );
        }
    }

    private void validateRequest(
            ScanType scanType,
            DetectionRequest request
    ) {

        if (scanType == null || request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A valid detection request is required."
            );
        }

        if (request.inputType() != InputType.TEXT) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Only text-based detection is currently supported."
            );
        }

        if (request.content() == null
                || request.content().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Detection content must not be blank."
            );
        }

        if (request.content().length()
                > geminiProperties.getMaxInputCharacters()) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Detection content exceeds the allowed length."
            );
        }
    }

    private void markFailedSafely(ScanRecord scan) {

        try {
            persistenceService.markFailed(scan);
        } catch (RuntimeException persistenceException) {
            log.error(
                    "Could not mark failed scan {}",
                    scan.getId(),
                    persistenceException
            );
        }
    }

    private ResponseStatusException mapProviderException(
            GeminiProviderException exception
    ) {

        return switch (exception.getReason()) {

            case QUOTA_EXCEEDED ->
                    new ResponseStatusException(
                            HttpStatus.TOO_MANY_REQUESTS,
                            "The AI provider quota is currently unavailable."
                    );

            case DISABLED, CONFIGURATION_ERROR,
                 TIMEOUT, PROVIDER_UNAVAILABLE, INVALID_RESPONSE ->
                    new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "The detection provider is temporarily unavailable."
                    );
        };
    }
}