package com.veripath.detection;

import com.veripath.detection.model.GeminiIndicator;
import com.veripath.provider.gemini.GeminiProviderException;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EvidenceValidator {

    public void validate(
            String submittedContent,
            List<GeminiIndicator> indicators
    ) {

        if (submittedContent == null || indicators == null) {
            throw GeminiProviderException.invalidResponse();
        }

        for (GeminiIndicator indicator : indicators) {

            String evidence = indicator.evidenceExcerpt();

            if (evidence == null
                    || evidence.isBlank()
                    || evidence.length() > 500
                    || !submittedContent.contains(evidence)) {

                throw GeminiProviderException.invalidResponse();
            }
        }
    }
}