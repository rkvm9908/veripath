package com.veripath.detection.model;

public record GeminiIndicator(
        String code,
        String severity,
        String description,
        String evidenceExcerpt
) {
}