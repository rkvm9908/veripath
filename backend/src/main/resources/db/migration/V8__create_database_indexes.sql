CREATE INDEX idx_scans_user_created
    ON scan_records (user_id, created_at DESC);

CREATE INDEX idx_scans_user_type
    ON scan_records (user_id, scan_type);

CREATE INDEX idx_scans_user_status
    ON scan_records (user_id, status);

CREATE INDEX idx_indicators_result
    ON risk_indicators (detection_result_id);

CREATE INDEX idx_usage_user_date
    ON usage_records (user_id, recorded_at DESC);