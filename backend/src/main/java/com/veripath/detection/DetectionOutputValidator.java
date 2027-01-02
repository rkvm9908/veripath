package com.veripath.detection;

import com.veripath.detection.model.GeminiAssessment;
import com.veripath.detection.model.GeminiIndicator;
import com.veripath.provider.gemini.GeminiProviderException;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Component
public class DetectionOutputValidator {

    private static final Set<String> CLASSIFICATIONS = Set.of(
            "LIKELY_SUSPICIOUS",
            "POTENTIALLY_RISKY",
            "NO_MAJOR_RISK_INDICATORS",
            "UNABLE_TO_DETERMINE"
    );

    private static final Set<String> INDICATOR_CODES = Set.of(
            "UNREALISTIC_SALARY",
            "ADVANCE_PAYMENT",
            "REGISTRATION_FEE",
            "GUARANTEED_SELECTION",
            "SUSPICIOUS_CONTACT",
            "UNVERIFIED_ORGANIZATION",
            "MISLEADING_CLAIMS",
            "SUSPICIOUS_LINK",
            "PRESSURE_TACTICS",
            "MISSING_ELIGIBILITY",
            "POOR_STRUCTURE"
    );

    private static final Set<String> SEVERITIES = Set.of(
            "LOW",
            "MEDIUM",
            "HIGH"
    );

    private final EvidenceValidator evidenceValidator;

    public DetectionOutputValidator(
            EvidenceValidator evidenceValidator
    ) {
        this.evidenceValidator = evidenceValidator;
    }

    public void validate(
            GeminiAssessment assessment,
            String submittedContent
    ) {

        if (assessment == null) {
            throw GeminiProviderException.invalidResponse();
        }

        if (!CLASSIFICATIONS.contains(assessment.classification())) {
            throw GeminiProviderException.invalidResponse();
        }

        BigDecimal riskScore = assessment.riskScore();

        if (riskScore == null
                || riskScore.compareTo(BigDecimal.ZERO) < 0
                || riskScore.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw GeminiProviderException.invalidResponse();
        }

        String explanation = assessment.explanation();

        if (explanation == null
                || explanation.isBlank()
                || explanation.length() > 3000) {
            throw GeminiProviderException.invalidResponse();
        }

        if (assessment.indicators().size() > INDICATOR_CODES.size()) {
            throw GeminiProviderException.invalidResponse();
        }

        Set<String> seenCodes = new HashSet<>();

        for (GeminiIndicator indicator : assessment.indicators()) {

            if (indicator == null
                    || !INDICATOR_CODES.contains(indicator.code())
                    || !SEVERITIES.contains(indicator.severity())
                    || indicator.description() == null
                    || indicator.description().isBlank()
                    || indicator.description().length() > 500) {

                throw GeminiProviderException.invalidResponse();
            }

            if (!seenCodes.add(indicator.code())) {
                throw GeminiProviderException.invalidResponse();
            }
        }

        evidenceValidator.validate(
                submittedContent,
                assessment.indicators()
        );
    }
}