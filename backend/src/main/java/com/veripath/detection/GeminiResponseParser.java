package com.veripath.detection;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.veripath.detection.model.GeminiAssessment;
import com.veripath.detection.model.GeminiIndicator;
import com.veripath.provider.gemini.GeminiProviderException;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class GeminiResponseParser {

    public GeminiAssessment parse(
            Map<String, Object> providerResponse
    ) {

        try {

            Object candidatesObject =
                    providerResponse.get("candidates");

            if (!(candidatesObject instanceof List<?> candidates)
                    || candidates.isEmpty()) {
                throw GeminiProviderException.invalidResponse();
            }

            Object candidateObject = candidates.get(0);

            Map<?, ?> candidate = requireMap(candidateObject);

            Map<?, ?> content = requireMap(
                    candidate.get("content")
            );

            Object partsObject = content.get("parts");

            if (!(partsObject instanceof List<?> parts)
                    || parts.isEmpty()) {
                throw GeminiProviderException.invalidResponse();
            }

            Map<?, ?> firstPart = requireMap(parts.get(0));

            Object textObject = firstPart.get("text");

            if (!(textObject instanceof String jsonText)
                    || jsonText.isBlank()) {
                throw GeminiProviderException.invalidResponse();
            }

            return parseAssessmentJson(jsonText);

        } catch (GeminiProviderException exception) {
            throw exception;

        } catch (RuntimeException exception) {
            throw GeminiProviderException.invalidResponse();
        }
    }

    private GeminiAssessment parseAssessmentJson(
            String jsonText
    ) {

        JsonElement rootElement =
                JsonParser.parseString(jsonText);

        if (!rootElement.isJsonObject()) {
            throw GeminiProviderException.invalidResponse();
        }

        JsonObject root = rootElement.getAsJsonObject();

        String classification = requiredString(
                root,
                "classification"
        );

        BigDecimal riskScore = requiredNumber(
                root,
                "riskScore"
        );

        String explanation = requiredString(
                root,
                "explanation"
        );

        JsonElement indicatorsElement = root.get("indicators");

        if (indicatorsElement == null
                || !indicatorsElement.isJsonArray()) {
            throw GeminiProviderException.invalidResponse();
        }

        JsonArray indicatorArray =
                indicatorsElement.getAsJsonArray();

        List<GeminiIndicator> indicators = new ArrayList<>();

        for (JsonElement element : indicatorArray) {

            if (!element.isJsonObject()) {
                throw GeminiProviderException.invalidResponse();
            }

            JsonObject indicator = element.getAsJsonObject();

            indicators.add(
                    new GeminiIndicator(
                            requiredString(indicator, "code"),
                            requiredString(indicator, "severity"),
                            requiredString(indicator, "description"),
                            requiredString(indicator, "evidenceExcerpt")
                    )
            );
        }

        return new GeminiAssessment(
                classification,
                riskScore,
                indicators,
                explanation
        );
    }

    private String requiredString(
            JsonObject object,
            String field
    ) {

        JsonElement value = object.get(field);

        if (value == null
                || !value.isJsonPrimitive()
                || !value.getAsJsonPrimitive().isString()) {
            throw GeminiProviderException.invalidResponse();
        }

        return value.getAsString();
    }

    private BigDecimal requiredNumber(
            JsonObject object,
            String field
    ) {

        JsonElement value = object.get(field);

        if (value == null
                || !value.isJsonPrimitive()
                || !value.getAsJsonPrimitive().isNumber()) {
            throw GeminiProviderException.invalidResponse();
        }

        return value.getAsBigDecimal();
    }

    private Map<?, ?> requireMap(Object value) {

        if (!(value instanceof Map<?, ?> map)) {
            throw GeminiProviderException.invalidResponse();
        }

        return map;
    }
}