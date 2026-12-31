# VERIPATH – Phase Status

## Approved planning decisions

- Product name: VERIPATH
- Frontend: Angular + TypeScript + Angular Material + SCSS + Chart.js
- Backend: Java + Spring Boot + Spring Security + Spring Data JPA + Jakarta Validation + Maven
- Database: PostgreSQL on Neon Free Tier
- ML runtime: Java-compatible; no Python runtime
- Deployment target: Cloudflare Pages + Render Docker + Neon, subject to free-tier verification
- Authentication: Google Sign-In with backend token verification
- AI: optional explanation only; ML-only fallback required

## Phase 3 setup status

- [x] Repository folder structure
- [x] Angular application shell
- [x] Spring Boot application shell
- [x] Environment-variable template
- [x] Git ignore rules
- [x] Minimal health endpoint
- [ ] Install dependencies and run frontend build
- [ ] Run backend Maven build and tests
- [ ] Configure local/Neon PostgreSQL connection
- [ ] Add initial Flyway migrations in the backend/database phase
- [ ] Configure Google OAuth credentials (never commit secrets)

This scaffold is not a completed application. Feature modules remain intentionally empty until their implementation phases.
