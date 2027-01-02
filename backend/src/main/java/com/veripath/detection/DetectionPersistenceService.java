package com.veripath.detection;

import com.veripath.dto.history.AiExplanationResponse;
import com.veripath.dto.history.DetectionResultDetailResponse;
import com.veripath.dto.history.RiskIndicatorResponse;
import com.veripath.detection.model.GeminiAssessment;
import com.veripath.detection.model.GeminiIndicator;
import com.veripath.entity.AiExplanation;
import com.veripath.entity.AppUser;
import com.veripath.entity.DetectionResult;
import com.veripath.entity.RiskIndicator;
import com.veripath.entity.ScanRecord;
import com.veripath.entity.UsageRecord;
import com.veripath.entity.enums.Classification;
import com.veripath.entity.enums.RiskSeverity;
import com.veripath.entity.enums.ScanStatus;
import com.veripath.entity.enums.UsageType;
import com.veripath.repository.AiExplanationRepository;
import com.veripath.repository.DetectionResultRepository;
import com.veripath.repository.RiskIndicatorRepository;
import com.veripath.repository.ScanRecordRepository;
import com.veripath.repository.UsageRecordRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class DetectionPersistenceService {

    private final ScanRecordRepository scanRecordRepository;
    private final DetectionResultRepository detectionResultRepository;
    private final RiskIndicatorRepository riskIndicatorRepository;
    private final AiExplanationRepository aiExplanationRepository;
    private final UsageRecordRepository usageRecordRepository;

    public DetectionPersistenceService(
            ScanRecordRepository scanRecordRepository,
            DetectionResultRepository detectionResultRepository,
            RiskIndicatorRepository riskIndicatorRepository,
            AiExplanationRepository aiExplanationRepository,
            UsageRecordRepository usageRecordRepository
    ) {
        this.scanRecordRepository = scanRecordRepository;
        this.detectionResultRepository = detectionResultRepository;
        this.riskIndicatorRepository = riskIndicatorRepository;
        this.aiExplanationRepository = aiExplanationRepository;
        this.usageRecordRepository = usageRecordRepository;
    }

    @Transactional
    public DetectionResultDetailResponse complete(
            ScanRecord scan,
            GeminiAssessment assessment,
            String providerModel
    ) {

        DetectionResult result = new DetectionResult();

        result.setScan(scan);
        result.setClassification(
                Classification.valueOf(assessment.classification())
        );
        result.setRiskScore(assessment.riskScore());
        result.setConfidenceScore(null);
        result.setProvider("GEMINI");
        result.setProviderModel(providerModel);

        DetectionResult savedResult =
                detectionResultRepository.save(result);

        List<RiskIndicator> indicators =
                assessment.indicators()
                        .stream()
                        .map(item -> createIndicator(savedResult, item))
                        .toList();

        List<RiskIndicator> savedIndicators =
                riskIndicatorRepository.saveAll(indicators);

        AiExplanation explanation = new AiExplanation();
        explanation.setDetectionResult(savedResult);
        explanation.setExplanation(assessment.explanation());

        AiExplanation savedExplanation =
                aiExplanationRepository.save(explanation);

        AppUser user = scan.getUser();

        UsageRecord usageRecord = new UsageRecord();
        usageRecord.setUser(user);
        usageRecord.setUsageType(
                scan.getScanType().name().equals("JOB_OFFER")
                        ? UsageType.JOB_SCAN
                        : UsageType.SCHOLARSHIP_SCAN
        );
        usageRecord.setQuantity(1);

        usageRecordRepository.save(usageRecord);

        Instant completedAt = Instant.now();

        scan.setStatus(ScanStatus.COMPLETED);
        scan.setCompletedAt(completedAt);

        scanRecordRepository.save(scan);

        List<RiskIndicatorResponse> indicatorResponses =
                savedIndicators.stream()
                        .map(this::mapIndicator)
                        .toList();

        AiExplanationResponse explanationResponse =
                new AiExplanationResponse(
                        savedExplanation.getId(),
                        savedExplanation.getExplanation(),
                        savedExplanation.getCreatedAt()
                );

        return new DetectionResultDetailResponse(
                savedResult.getId(),
                savedResult.getClassification(),
                savedResult.getRiskScore(),
                savedResult.getProvider(),
                savedResult.getProviderModel(),
                savedResult.getCreatedAt(),
                indicatorResponses,
                explanationResponse
        );
    }

    @Transactional
    public void markFailed(ScanRecord scan) {

        scan.setStatus(ScanStatus.FAILED);
        scan.setCompletedAt(Instant.now());

        scanRecordRepository.save(scan);
    }

    private RiskIndicator createIndicator(
            DetectionResult result,
            GeminiIndicator source
    ) {

        RiskIndicator indicator = new RiskIndicator();

        indicator.setDetectionResult(result);
        indicator.setIndicatorCode(source.code());

        // The approved indicator code is also the canonical category.
        indicator.setCategory(source.code());

        indicator.setSeverity(
                RiskSeverity.valueOf(source.severity())
        );

        indicator.setDescription(source.description());
        indicator.setEvidenceExcerpt(source.evidenceExcerpt());

        return indicator;
    }

    private RiskIndicatorResponse mapIndicator(
            RiskIndicator indicator
    ) {

        return new RiskIndicatorResponse(
                indicator.getId(),
                indicator.getIndicatorCode(),
                indicator.getCategory(),
                indicator.getSeverity(),
                indicator.getDescription(),
                indicator.getEvidenceExcerpt()
        );
    }
}