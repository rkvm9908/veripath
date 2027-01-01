# VERIPATH – System Architecture

**Version:** 2.0  
**Status:** Approved design

## 1. Architecture Overview

VERIPATH uses a layered client-server architecture.

### Frontend
Angular application responsible for:
- Authentication UI.
- Dashboard.
- Job and scholarship text forms.
- Detection result presentation.
- Scan history.
- Profile and preferences.
- User-facing privacy and AI disclosures.

### Backend
Spring Boot REST application responsible for:
- Google ID-token verification.
- Session and authorization management.
- Approved tester allowlist.
- Request validation and rate limiting.
- Detection orchestration.
- Gemini provider communication.
- Output validation.
- Persistence and history.
- Centralized error handling.

### Database
Neon PostgreSQL stores:
- User profiles.
- Scan records.
- Detection results.
- Risk indicators.
- AI explanations.
- User preferences.
- Usage records.

### External AI Provider
Gemini API is accessed only by the Spring Boot backend over HTTPS.

The browser must never receive the Gemini API key.

## 2. Logical Architecture

Angular Frontend
    |
    | HTTPS / JSON / Session Cookie
    v
Spring Boot REST API
    |
    +-- Security and Authentication
    |
    +-- Tester Access Control
    |
    +-- Detection Application Services
    |       |
    |       +-- Input Validation
    |       |
    |       +-- Prompt Construction
    |       |
    |       +-- Gemini Provider Adapter
    |       |
    |       +-- Structured Output Validation
    |       |
    |       +-- Evidence Validation
    |
    +-- Repository Layer
            |
            v
       Neon PostgreSQL

Gemini Provider Adapter
    |
    | HTTPS + x-goog-api-key
    v
Gemini API

## 3. Detection Processing Flow

1. Authenticated tester submits synthetic text.
2. Backend obtains the authenticated user from the security context.
3. Backend checks the tester allowlist.
4. Backend validates scan type, input type and content.
5. Backend creates a scan record.
6. Detection service constructs a constrained prompt.
7. Gemini adapter sends the request to the configured Gemini endpoint.
8. Backend validates the returned JSON structure.
9. Backend validates enum values, numeric ranges and field lengths.
10. Backend checks every evidence excerpt against submitted text.
11. Backend persists the detection result, indicators and explanation.
12. Backend marks the scan COMPLETED.
13. Frontend displays the persisted result.

## 4. Failure Handling

- Invalid input: return a validation error.
- Unapproved tester: deny access.
- Provider timeout: mark scan FAILED.
- Provider quota exhaustion: mark scan FAILED.
- Provider unavailable: mark scan FAILED.
- Invalid model response: mark scan FAILED.
- Database persistence failure: rollback the transaction and safely record failure where possible.

No ML fallback or fabricated response is permitted.

`UNABLE_TO_DETERMINE` is a valid model classification only when the provider successfully responds but the submitted content does not support a meaningful assessment.

## 5. Security Architecture

- Google ID-token verification occurs on the backend.
- Session-based authentication remains unchanged.
- CSRF protection remains enabled.
- CORS uses explicit allowed origins.
- Tester allowlist is checked server-side.
- Gemini key is loaded from environment configuration.
- External calls use TLS and bounded timeouts.
- Prompt content is treated as untrusted data.
- Model output is treated as untrusted data.
- No model-generated tool or function calls are executed.
- Logs must not contain secrets or submitted content.
- User data access is scoped to the authenticated user.

## 6. Configuration

The backend will support environment-based configuration for:
- Gemini API key.
- Gemini model identifier.
- Gemini request timeout.
- Gemini output token limit.
- Approved tester email allowlist.
- Per-user and per-IP request limits.

No credential is committed to source control.

## 7. Deployment

- Frontend: Cloudflare Pages.
- Backend: Render Free Docker.
- Database: Neon PostgreSQL Free Tier.
- Secrets: deployment environment variables.

Live Gemini calls remain disabled until the external service policy gate is cleared.

## 8. Architecture Constraints

- No Python runtime.
- No Node.js backend.
- No React.
- No local ML runtime.
- No model training.
- No mandatory paid infrastructure.
- No unapproved architecture changes.