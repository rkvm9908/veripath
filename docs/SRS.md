# VERIPATH – Software Requirements Specification

**Version:** 2.0  
**Status:** Approved for Phase 6A documentation review  
**Purpose:** Academic demonstration and controlled testing

## 1. Introduction

VERIPATH is a web-based system that analyses synthetic job-offer and scholarship text to identify potentially suspicious indicators and provide an understandable risk assessment.

The initial detection engine uses the Gemini API through a secured Spring Boot backend. VERIPATH does not train, host or maintain its own machine-learning model.

## 2. Project Scope

### 2.1 Included

- Google authentication and server-side identity verification.
- Controlled tester access.
- Job-offer text analysis.
- Scholarship text analysis.
- Gemini API integration through the backend.
- Structured classification and heuristic risk score.
- Risk indicators and AI-generated explanation.
- Scan history and result retrieval.
- User profile and theme preferences.
- Dashboard and reporting features already defined in the project.
- Security, validation, monitoring and automated tests.

### 2.2 Excluded from Initial Detection Release

- Model training and dataset preparation.
- Local ML inference or ML fallback.
- URL scanning.
- Document and file uploads.
- Public self-service access to detection.
- Processing real personal or confidential information.
- Claims that the output proves an offer is fraudulent.

## 3. Intended Users

The initial release is restricted to pre-approved adult testers participating in academic demonstration and controlled testing.

The detection endpoints must not be available to unapproved users, even if they have a valid Google account.

The backend must enforce the tester allowlist. Frontend-only access checks are insufficient.

## 4. Functional Requirements

| ID | Requirement |
|---|---|
| FR-01 | Users shall authenticate through Google Sign-In. |
| FR-02 | Backend shall verify Google identity tokens. |
| FR-03 | Detection access shall be restricted to approved testers. |
| FR-04 | Users shall submit synthetic job-offer text. |
| FR-05 | Users shall submit synthetic scholarship text. |
| FR-06 | Backend shall validate text before external processing. |
| FR-07 | Backend shall invoke Gemini through a provider adapter. |
| FR-08 | Gemini output shall be validated against a strict response schema. |
| FR-09 | Results shall contain a classification, heuristic risk score, risk indicators and explanation. |
| FR-10 | Evidence excerpts shall be validated against the submitted text. |
| FR-11 | Completed results shall be persisted in PostgreSQL. |
| FR-12 | Provider failures shall result in a FAILED scan, not a fabricated result. |
| FR-13 | Users shall only view or delete their own scans. |
| FR-14 | Users shall view their scan history and dashboard. |
| FR-15 | Users shall manage supported profile and theme preferences. |

## 5. Non-Functional Requirements

### Security
- Keep Gemini credentials on the backend.
- Use HTTPS for external communication.
- Enforce authentication and authorization.
- Protect against CSRF, XSS, SQL injection, prompt injection and broken access control.
- Apply input validation, request limits and provider timeouts.
- Never log API keys or submitted text.
- Return safe error responses without internal stack traces.

### Reliability
- Handle provider timeout, quota exhaustion and invalid responses.
- Do not silently switch to a paid service or model.
- Do not return mock or fabricated detection results as real results.
- Use database transactions for result persistence.

### Usability
- Responsive desktop, tablet and mobile layouts.
- Consistent light, dark and system themes.
- Accessible forms, errors, loading states and result indicators.
- Respect reduced-motion preferences.

### Maintainability
- Keep controllers, services, repositories and provider integration separate.
- Use typed request and response DTOs.
- Use Flyway for database migrations.
- Keep automated tests independent of live Gemini credentials.

## 6. Detection Output

The detection response shall contain:

- Classification:
  - `LIKELY_SUSPICIOUS`
  - `POTENTIALLY_RISKY`
  - `NO_MAJOR_RISK_INDICATORS`
  - `UNABLE_TO_DETERMINE`
- `riskScore`: heuristic assessment from 0 to 100, not a probability.
- Provider identifier.
- Provider model identifier.
- Risk indicators with approved category codes, severity, descriptions and evidence excerpts.
- AI explanation.

A confidence score shall not be presented as a probability or used as a user-facing reliability claim.

## 7. Approved Risk Indicator Categories

- `UNREALISTIC_SALARY`
- `ADVANCE_PAYMENT`
- `REGISTRATION_FEE`
- `GUARANTEED_SELECTION`
- `SUSPICIOUS_CONTACT`
- `UNVERIFIED_ORGANIZATION`
- `MISLEADING_CLAIMS`
- `SUSPICIOUS_LINK`
- `PRESSURE_TACTICS`
- `MISSING_ELIGIBILITY`
- `POOR_STRUCTURE`

## 8. Data and Privacy

Only synthetic test content is permitted in the initial release.

Users must be warned not to submit personal, confidential, sensitive or real recruitment/scholarship information.

The Gemini API Free Tier may use submitted prompts and responses to improve Google products and may involve human review. Therefore, synthetic-only input is mandatory.

No real user content shall be sent to Gemini in this release.

## 9. External Service Policy Gate

The Gemini API academic-only use case requires written clarification from Google before live API calls are enabled.

Until that clarification is obtained:
- Keep live Gemini invocation disabled.
- Do not enable paid billing.
- Do not silently change to a paid tier.
- Continue development and automated testing using mocked HTTP responses.

## 10. Technology Stack

### Frontend
Angular, TypeScript, Angular Material, SCSS and Chart.js.

### Backend
Java 21, Spring Boot, Spring Security, Spring REST, Spring Data JPA, Jakarta Validation and Maven.

### Database
Neon PostgreSQL Free Tier.

### Deployment
Cloudflare Pages, Render Free Docker and Neon Free Tier, subject to provider limits and availability.

## 11. Acceptance Criteria

- Only approved testers can access detection endpoints.
- Both detection types accept valid synthetic text.
- Invalid or oversized input is rejected.
- Gemini responses are schema-validated.
- Evidence excerpts must match the submitted content.
- Successful results are persisted and retrievable by their owner.
- Provider failures do not produce fabricated classifications.
- API keys and submitted content do not appear in logs.
- Tests run without a live Gemini API key.
- Existing authentication, profile, dashboard and history features remain functional.