CREATE TABLE detection_results (
    id UUID PRIMARY KEY,
    scan_id UUID NOT NULL UNIQUE,
    classification VARCHAR(40) NOT NULL,
    risk_score NUMERIC(5,2) NOT NULL,
    confidence_score NUMERIC(5,2) NOT NULL,
    model_version VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_detection_results_scan
        FOREIGN KEY (scan_id)
        REFERENCES scan_records(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_detection_results_classification
        CHECK (
            classification IN (
                'LIKELY_SUSPICIOUS',
                'POTENTIALLY_RISKY',
                'NO_MAJOR_RISK_INDICATORS',
                'UNABLE_TO_DETERMINE'
            )
        ),

    CONSTRAINT chk_detection_results_risk_score
        CHECK (risk_score BETWEEN 0 AND 100),

    CONSTRAINT chk_detection_results_confidence_score
        CHECK (confidence_score BETWEEN 0 AND 100)
);