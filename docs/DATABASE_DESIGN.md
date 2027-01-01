# VERIPATH – Database Design

**Version:** 2.0  
**Database:** PostgreSQL / Neon  
**Migration Strategy:** Flyway

## 1. Database Overview

The database contains seven entities:

1. users
2. scan_records
3. detection_results
4. risk_indicators
5. ai_explanations
6. user_preferences
7. usage_records

## 2. Entity Relationships

- One user has many scan records.
- One user has one optional user preference.
- One user has many usage records.
- One scan record has at most one detection result.
- One detection result has many risk indicators.
- One detection result has at most one AI explanation.

## 3. Table Definitions

### users

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| google_subject | VARCHAR(255) | UNIQUE, NOT NULL |
| email | VARCHAR(320) | UNIQUE, NOT NULL |
| full_name | VARCHAR(150) | NOT NULL |
| profile_image_url | TEXT | NULL |
| created_at | TIMESTAMPTZ | NOT NULL |
| updated_at | TIMESTAMPTZ | NOT NULL |

### scan_records

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| user_id | UUID | FK users.id |
| scan_type | VARCHAR(30) | JOB_OFFER / SCHOLARSHIP |
| input_type | VARCHAR(20) | TEXT / URL / DOCUMENT |
| input_content | TEXT | NOT NULL |
| source_url | TEXT | NULL |
| status | VARCHAR(20) | PENDING / PROCESSING / COMPLETED / FAILED |
| created_at | TIMESTAMPTZ | NOT NULL |
| completed_at | TIMESTAMPTZ | NULL |

Initial Gemini detection supports TEXT only. Existing enum values remain for compatibility and future approved scope.

### detection_results

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| scan_id | UUID | UNIQUE FK scan_records.id |
| classification | VARCHAR(40) | NOT NULL |
| risk_score | NUMERIC(5,2) | NOT NULL, 0–100 |
| confidence_score | NUMERIC(5,2) | NULL, legacy compatibility |
| provider | VARCHAR(100) | NOT NULL |
| provider_model | VARCHAR(150) | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

New Gemini records use provider = GEMINI.

The risk score is a heuristic assessment and not a probability.

The confidence_score column is retained only to preserve compatibility with historical data. New API contracts do not expose it.

### risk_indicators

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| detection_result_id | UUID | FK detection_results.id |
| indicator_code | VARCHAR(100) | NOT NULL |
| category | VARCHAR(50) | Approved indicator category |
| severity | VARCHAR(20) | LOW / MEDIUM / HIGH |
| description | TEXT | NOT NULL |
| evidence_excerpt | TEXT | NULL |

Approved categories:

- UNREALISTIC_SALARY
- ADVANCE_PAYMENT
- REGISTRATION_FEE
- GUARANTEED_SELECTION
- SUSPICIOUS_CONTACT
- UNVERIFIED_ORGANIZATION
- MISLEADING_CLAIMS
- SUSPICIOUS_LINK
- PRESSURE_TACTICS
- MISSING_ELIGIBILITY
- POOR_STRUCTURE

### ai_explanations

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| detection_result_id | UUID | UNIQUE FK detection_results.id |
| explanation | TEXT | NOT NULL |
| created_at | TIMESTAMPTZ | NOT NULL |

Provider and model metadata are stored in detection_results to avoid duplicate metadata.

New successful Gemini detections must have an explanation. The relationship remains optional at database level to preserve compatibility with historical records.

### user_preferences

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| user_id | UUID | UNIQUE FK users.id |
| theme | VARCHAR(20) | LIGHT / DARK / SYSTEM |
| updated_at | TIMESTAMPTZ | NOT NULL |

### usage_records

| Column | Type | Constraints |
|---|---|---|
| id | UUID | PK |
| user_id | UUID | FK users.id |
| usage_type | VARCHAR(40) | NOT NULL |
| quantity | INTEGER | NOT NULL, greater than 0 |
| recorded_at | TIMESTAMPTZ | NOT NULL |

## 4. Indexes

Existing indexes remain:

- idx_scans_user_created
- idx_scans_user_type
- idx_scans_user_status
- idx_indicators_result
- idx_usage_user_date

## 5. Referential Integrity

Foreign keys use ON DELETE CASCADE according to the existing schema.

User-scoped access must always be enforced in application services using the authenticated user identity.

Frontend-supplied user IDs must never be trusted for ownership decisions.

## 6. Flyway Migration History

- V1: users table
- V2: scan_records table
- V3: detection_results table
- V4: risk_indicators table
- V5: ai_explanations table
- V6: user_preferences table
- V7: usage_records table
- V8: database indexes
- V9: Gemini provider metadata and nullable legacy confidence score

Existing V1–V8 migration files must not be edited.

## 7. V9 Migration Behaviour

- Make confidence_score nullable.
- Rename model_version to provider_model.
- Expand provider_model to VARCHAR(150).
- Add provider to detection_results.
- Backfill provider/model metadata from existing AI explanations.
- Mark old records without provider metadata as LEGACY_ML.
- Remove duplicate provider/model columns from ai_explanations.

## 8. Data Retention and Limits

Input length limits, retention period and usage quotas must be finalized before production-like release. They must be configurable and documented rather than silently assumed.