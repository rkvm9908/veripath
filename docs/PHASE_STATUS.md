# VERIPATH – Phase Status

## Approved Project Decisions

- Product: VERIPATH
- Frontend: Angular + TypeScript + Angular Material + SCSS + Chart.js
- Backend: Java 21 + Spring Boot + Spring Security + Spring Data JPA + Jakarta Validation + Maven
- Database: Neon PostgreSQL Free Tier
- Authentication: Google Sign-In with backend token verification
- Deployment: Cloudflare Pages + Render Free Docker + Neon Free
- Detection provider: Gemini API through the Spring Boot backend
- Detection approach: API-only; no local model training or inference
- Initial detection input: Synthetic TEXT only
- Intended audience: Academic demonstration and controlled testing
- Detection access: Pre-approved adult testers only

## Approved Scope Changes

- Local ML training removed.
- Dataset preparation removed.
- ML fallback removed.
- Gemini API is the primary detection provider.
- Confidence score removed from the new API response.
- Risk score is a heuristic assessment, not a probability.
- URL and document analysis deferred.
- Live Gemini API calls remain disabled pending written Google policy clarification.
- Synthetic test content only.

## Completed Phases

- [x] Phase 1 – Requirements and planning
- [x] Phase 2 – Architecture and design
- [x] Phase 3 – Project setup
- [x] Phase 4 – Backend foundation, authentication, profile, dashboard and history implementation

## Current Phase

### Phase 6A – Documentation and Database Revision

- [x] SRS v2.0 prepared
- [x] System architecture v2.0 prepared
- [x] Module structure v2.0 prepared
- [x] Database design v2.0 prepared
- [x] API documentation v2.0 prepared
- [x] V9 migration prepared for review
- [ ] Local migration validation
- [ ] Documentation review and approval

### Phase 6B – Gemini Backend Integration

- [ ] Gemini configuration
- [ ] Secure provider adapter
- [ ] Prompt construction
- [ ] Structured response parsing
- [ ] Output validation
- [ ] Evidence validation
- [ ] Mock HTTP tests

### Phase 6C – Detection Workflow

- [ ] Job detection service
- [ ] Scholarship detection service
- [ ] Persistence integration
- [ ] Tester allowlist
- [ ] Rate limiting
- [ ] Failure handling

### Phase 6D – Security and QA

- [ ] Security tests
- [ ] Validation tests
- [ ] Provider failure tests
- [ ] Ownership and authorization tests
- [ ] Regression tests
- [ ] Documentation verification

## CI Status

Backend CI was successful in the last checked GitHub Actions run.

Frontend CI was failing at the frontend test step because frontend implementation was not yet completed at that time. Recheck after frontend implementation.

## Development Rules

- Preserve approved architecture and technology stack.
- Do not introduce paid dependencies.
- Never commit secrets.
- Never claim tests passed without execution.
- Do not modify existing Flyway migrations.
- Review each phase before proceeding.