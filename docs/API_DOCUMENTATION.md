# VERIPATH – API Documentation

**Version:** 2.0  
**Base Path:** /api/v1  
**Content Type:** application/json  
**Authentication:** Session cookie after Google ID-token verification

## 1. General Conventions

- UUID identifiers.
- UTC ISO-8601 timestamps.
- JSON request and response bodies.
- Session-based authentication.
- CSRF protection for state-changing requests.
- Authenticated user ownership enforced by backend.

Standard success response:

{
  "success": true,
  "data": {}
}

Standard error response:

{
  "timestamp": "2027-01-01T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/api/v1/example",
  "fieldErrors": {}
}

## 2. Authentication

### POST /auth/google

Verifies the Google ID token and creates an authenticated session.

Request:

{
  "idToken": "GOOGLE_ID_TOKEN"
}

Successful response:

{
  "success": true,
  "data": {
    "id": "UUID",
    "email": "tester@example.com",
    "fullName": "Approved Tester",
    "profileImageUrl": null
  },
  "message": "Authentication successful"
}

### GET /auth/csrf

Returns the CSRF token and expected header/parameter names.

### GET /auth/me

Returns the authenticated user's profile.

### POST /auth/logout

Invalidates the current session and clears the session cookie.

Response: 204 No Content.

## 3. Profile

### GET /users/me

Returns the authenticated user's profile.

### PATCH /users/me

Updates explicitly editable profile fields.

Request:

{
  "fullName": "Updated Tester Name"
}

Google subject, verified email and Google profile image cannot be overwritten through this endpoint.

## 4. Preferences

### GET /users/me/preferences

Returns the user's theme preference.

### PUT /users/me/preferences

Request:

{
  "theme": "DARK"
}

Supported values: LIGHT, DARK, SYSTEM.

## 5. Dashboard

### GET /dashboard/summary

Returns:
- totalScans
- jobOfferScans
- scholarshipScans
- riskDistribution
- recentScans

Risk distribution contains:
- likelySuspicious
- potentiallyRisky
- noMajorRiskIndicators
- unableToDetermine

## 6. Detection

Detection endpoints are restricted to authenticated and approved testers.

Initial release supports TEXT only.

### POST /detections/jobs

Request:

{
  "inputType": "TEXT",
  "content": "Synthetic job offer test content"
}

### POST /detections/scholarships

Request:

{
  "inputType": "TEXT",
  "content": "Synthetic scholarship test content"
}

Successful response:

{
  "success": true,
  "data": {
    "scanId": "UUID",
    "status": "COMPLETED",
    "result": {
      "resultId": "UUID",
      "classification": "POTENTIALLY_RISKY",
      "riskScore": 72.5,
      "provider": "GEMINI",
      "providerModel": "configured-model-id",
      "indicators": [
        {
          "code": "ADVANCE_PAYMENT",
          "severity": "HIGH",
          "description": "An upfront payment is requested.",
          "evidenceExcerpt": "Synthetic evidence excerpt"
        }
      ],
      "aiExplanation": {
        "explanation": "Assessment explanation."
      }
    },
    "createdAt": "2027-01-01T12:00:00Z",
    "completedAt": "2027-01-01T12:00:02Z"
  }
}

The example values are illustrative only. They must never be returned as hardcoded detection results.

### Classification values

- LIKELY_SUSPICIOUS
- POTENTIALLY_RISKY
- NO_MAJOR_RISK_INDICATORS
- UNABLE_TO_DETERMINE

### Risk score

A heuristic score between 0 and 100. It is not a probability or guarantee.

### Provider metadata

- provider: GEMINI for new Gemini results.
- providerModel: configured model identifier.

### Error behaviour

- 400: Invalid request.
- 401: Unauthenticated.
- 403: Authenticated but not authorized or not approved.
- 429: Application request limit exceeded.
- 502/503: Provider unavailable or provider response invalid, according to centralized error mapping.
- 500: Unexpected internal error.

Provider failures must not return fabricated results.

A scan that cannot be completed because of provider failure must be marked FAILED.

## 7. Scan History

### GET /scans

Supports pagination and existing filters:

- page
- size
- sort
- scanType
- status
- classification
- from
- to
- search

### GET /scans/{scanId}

Returns a scan only if it belongs to the authenticated user.

### DELETE /scans/{scanId}

Deletes the authenticated user's scan and dependent records.

Response: 204 No Content.

## 8. Security Requirements

- Never accept user ownership from request payloads.
- Validate all request fields.
- Do not expose Gemini API credentials.
- Do not expose provider stack traces.
- Validate Gemini output before persistence.
- Verify evidence excerpts against submitted text.
- Never render model-generated raw HTML.
- Do not log submitted content or secrets.
- Enforce tester allowlist on the backend.

## 9. Scope Restrictions

URL and DOCUMENT input types are not enabled for initial Gemini detection.

Live Gemini API calls remain disabled until the external service policy clarification gate is cleared.