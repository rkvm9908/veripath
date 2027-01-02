package com.veripath.detection;

import com.veripath.detection.model.GeminiAssessment;
import com.veripath.provider.gemini.GeminiProviderException;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeminiResponseParserTest {

    private final GeminiResponseParser parser =
            new GeminiResponseParser();

    @Test
    void shouldParseValidGeminiResponse() {

        String json = """
                {
                  "classification": "POTENTIALLY_RISKY",
                  "riskScore": 72.5,
                  "indicators": [
                    {
                      "code": "ADVANCE_PAYMENT",
                      "severity": "HIGH",
                      "description": "An upfront payment is requested.",
                      "evidenceExcerpt": "Pay registration fee"
                    }
                  ],
                  "explanation": "The offer requests an upfront payment."
                }
                """;

        Map<String, Object> response = Map.of(
                "candidates",
                List.of(
                        Map.of(
                                "content",
                                Map.of(
                                        "parts",
                                        List.of(
                                                Map.of("text", json)
                                        )
                                )
                        )
                )
        );

        GeminiAssessment result = parser.parse(response);

        assertEquals(
                "POTENTIALLY_RISKY",
                result.classification()
        );

        assertEquals(
                0,
                result.riskScore().compareTo(
                        new java.math.BigDecimal("72.5")
                )
        );

        assertEquals(1, result.indicators().size());

        assertEquals(
                "ADVANCE_PAYMENT",
                result.indicators().get(0).code()
        );
    }

    @Test
    void shouldRejectMalformedResponse() {

        Map<String, Object> response = Map.of(
                "candidates",
                List.of(
                        Map.of(
                                "content",
                                Map.of(
                                        "parts",
                                        List.of(
                                                Map.of(
                                                        "text",
                                                        "not valid json"
                                                )
                                        )
                                )
                        )
                )
        );

        assertThrows(
                GeminiProviderException.class,
                () -> parser.parse(response)
        );
    }

    @Test
    void shouldRejectMissingCandidates() {

        assertThrows(
                GeminiProviderException.class,
                () -> parser.parse(Map.of())
        );
    }
}