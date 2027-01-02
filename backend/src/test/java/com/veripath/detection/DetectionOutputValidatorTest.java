package com.veripath.detection;

import com.veripath.detection.model.GeminiAssessment;
import com.veripath.detection.model.GeminiIndicator;
import com.veripath.provider.gemini.GeminiProviderException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DetectionOutputValidatorTest {

    private final DetectionOutputValidator validator =
            new DetectionOutputValidator(
                    new EvidenceValidator()
            );

    @Test
    void shouldAcceptValidAssessment() {

        GeminiAssessment assessment = new GeminiAssessment(
                "POTENTIALLY_RISKY",
                new BigDecimal("72.5"),
                List.of(
                        new GeminiIndicator(
                                "ADVANCE_PAYMENT",
                                "HIGH",
                                "An upfront payment is requested.",
                                "Pay registration fee"
                        )
                ),
                "The submitted offer requests an upfront payment."
        );

        assertDoesNotThrow(
                () -> validator.validate(
                        assessment,
                        "Selected candidates must Pay registration fee"
                )
        );
    }

    @Test
    void shouldRejectRiskScoreAbove100() {

        GeminiAssessment assessment = new GeminiAssessment(
                "POTENTIALLY_RISKY",
                new BigDecimal("120"),
                List.of(),
                "Assessment explanation."
        );

        assertThrows(
                GeminiProviderException.class,
                () -> validator.validate(
                        assessment,
                        "Synthetic test content"
                )
        );
    }

    @Test
    void shouldRejectUnknownClassification() {

        GeminiAssessment assessment = new GeminiAssessment(
                "FRAUD_CONFIRMED",
                new BigDecimal("80"),
                List.of(),
                "Assessment explanation."
        );

        assertThrows(
                GeminiProviderException.class,
                () -> validator.validate(
                        assessment,
                        "Synthetic test content"
                )
        );
    }

    @Test
    void shouldRejectEvidenceNotPresentInSubmittedContent() {

        GeminiAssessment assessment = new GeminiAssessment(
                "POTENTIALLY_RISKY",
                new BigDecimal("70"),
                List.of(
                        new GeminiIndicator(
                                "ADVANCE_PAYMENT",
                                "HIGH",
                                "Payment requested.",
                                "Pay 5000 immediately"
                        )
                ),
                "Assessment explanation."
        );

        assertThrows(
                GeminiProviderException.class,
                () -> validator.validate(
                        assessment,
                        "This offer does not mention any payment."
                )
        );
    }

    @Test
    void shouldRejectDuplicateIndicatorCodes() {

        GeminiAssessment assessment = new GeminiAssessment(
                "POTENTIALLY_RISKY",
                new BigDecimal("70"),
                List.of(
                        new GeminiIndicator(
                                "ADVANCE_PAYMENT",
                                "HIGH",
                                "Payment requested.",
                                "Pay registration fee"
                        ),
                        new GeminiIndicator(
                                "ADVANCE_PAYMENT",
                                "MEDIUM",
                                "Another payment requested.",
                                "Pay registration fee"
                        )
                ),
                "Assessment explanation."
        );

        assertThrows(
                GeminiProviderException.class,
                () -> validator.validate(
                        assessment,
                        "Pay registration fee"
                )
        );
    }
}