CREATE TABLE scan_records (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    scan_type VARCHAR(30) NOT NULL,
    input_type VARCHAR(30) NOT NULL,
    input_content TEXT,
    source_url TEXT,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,

    CONSTRAINT fk_scan_records_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_scan_records_scan_type
        CHECK (scan_type IN ('JOB_OFFER', 'SCHOLARSHIP')),

    CONSTRAINT chk_scan_records_input_type
        CHECK (input_type IN ('TEXT', 'URL', 'DOCUMENT')),

    CONSTRAINT chk_scan_records_status
        CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'))
);