CREATE TABLE risk_indicators (
    id UUID PRIMARY KEY,
    detection_result_id UUID NOT NULL,
    indicator_code VARCHAR(100) NOT NULL,
    category VARCHAR(100) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    description TEXT NOT NULL,
    evidence_excerpt TEXT,

    CONSTRAINT fk_risk_indicators_result
        FOREIGN KEY (detection_result_id)
        REFERENCES detection_results(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_risk_indicators_severity
        CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH')),

    CONSTRAINT chk_risk_indicators_category
        CHECK (
            category IN (
                'UNREALISTIC_SALARY',
                'ADVANCE_PAYMENT',
                'REGISTRATION_FEE',
                'GUARANTEED_SELECTION',
                'SUSPICIOUS_CONTACT',
                'UNVERIFIED_ORGANIZATION',
                'MISLEADING_CLAIMS',
                'SUSPICIOUS_LINK',
                'PRESSURE_TACTICS',
                'MISSING_ELIGIBILITY',
                'POOR_STRUCTURE'
            )
        )
);