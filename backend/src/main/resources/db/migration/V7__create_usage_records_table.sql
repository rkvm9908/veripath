CREATE TABLE usage_records (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    usage_type VARCHAR(50) NOT NULL,
    quantity INTEGER NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_usage_records_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_usage_records_type
        CHECK (
            usage_type IN (
                'JOB_SCAN',
                'SCHOLARSHIP_SCAN',
                'REPORT_DOWNLOAD'
            )
        ),

    CONSTRAINT chk_usage_records_quantity
        CHECK (quantity > 0)
);