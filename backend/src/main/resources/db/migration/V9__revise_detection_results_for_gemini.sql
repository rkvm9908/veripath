-- VERIPATH V9
-- Moves provider/model metadata to detection_results.
-- Preserves existing V1-V8 migration history and existing result data.

ALTER TABLE detection_results
    ALTER COLUMN confidence_score DROP NOT NULL;

ALTER TABLE detection_results
    RENAME COLUMN model_version TO provider_model;

ALTER TABLE detection_results
    ALTER COLUMN provider_model TYPE VARCHAR(150);

ALTER TABLE detection_results
    ADD COLUMN provider VARCHAR(100);

-- Preserve provider/model metadata where an AI explanation exists.
UPDATE detection_results dr
SET
    provider = COALESCE(
        NULLIF(UPPER(ae.provider), ''),
        'LEGACY_ML'
    ),
    provider_model = COALESCE(
        NULLIF(ae.model_name, ''),
        dr.provider_model
    )
FROM ai_explanations ae
WHERE ae.detection_result_id = dr.id;

-- Existing records without AI explanation metadata are legacy records.
UPDATE detection_results
SET provider = 'LEGACY_ML'
WHERE provider IS NULL;

ALTER TABLE detection_results
    ALTER COLUMN provider SET NOT NULL;

-- Provider/model metadata now has one source of truth.
ALTER TABLE ai_explanations
    DROP COLUMN provider,
    DROP COLUMN model_name;