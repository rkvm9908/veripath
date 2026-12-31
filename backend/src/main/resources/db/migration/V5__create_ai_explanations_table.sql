CREATE TABLE ai_explanations (
    id UUID PRIMARY KEY,
    detection_result_id UUID NOT NULL UNIQUE,
    explanation TEXT NOT NULL,
    provider VARCHAR(100) NOT NULL,
    model_name VARCHAR(150),
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT fk_ai_explanations_result
        FOREIGN KEY (detection_result_id)
        REFERENCES detection_results(id)
        ON DELETE CASCADE
);