package com.veripath.entity;

import com.veripath.entity.enums.RiskSeverity;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "risk_indicators")
public class RiskIndicator {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "detection_result_id", nullable = false)
    private DetectionResult detectionResult;

    @Column(name = "indicator_code", nullable = false, length = 100)
    private String indicatorCode;

    @Column(nullable = false, length = 100)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RiskSeverity severity;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "evidence_excerpt", columnDefinition = "text")
    private String evidenceExcerpt;

    public UUID getId() {
        return id;
    }

    public DetectionResult getDetectionResult() {
        return detectionResult;
    }

    public void setDetectionResult(DetectionResult detectionResult) {
        this.detectionResult = detectionResult;
    }

    public String getIndicatorCode() {
        return indicatorCode;
    }

    public void setIndicatorCode(String indicatorCode) {
        this.indicatorCode = indicatorCode;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public RiskSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(RiskSeverity severity) {
        this.severity = severity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEvidenceExcerpt() {
        return evidenceExcerpt;
    }

    public void setEvidenceExcerpt(String evidenceExcerpt) {
        this.evidenceExcerpt = evidenceExcerpt;
    }
}