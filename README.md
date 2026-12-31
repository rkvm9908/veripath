# VERIPATH

Intelligent Fake Job Offer & Scholarship Detection System.

## Approved technology baseline

- Frontend: Angular 22, TypeScript, Angular Material, SCSS, Chart.js
- Backend: Java 21, Spring Boot 4.2.1, Spring Security, Spring Data JPA, Jakarta Validation, Maven
- Database: PostgreSQL (Neon Free Tier)
- Migrations: Flyway
- Deployment target: Cloudflare Pages + Render Docker + Neon (free-tier compatibility must be rechecked before deployment)

## Prerequisites

- Node.js 24.15.0 (Angular 22 supported runtime)
- npm 10+
- JDK 21
- Maven 3.6.3+
- PostgreSQL for local development, or a Neon connection

The Angular 22 compatibility matrix lists Node `^22.22.3 || ^24.15.0 || ^26.0.0`, TypeScript `>=6.0.0 <6.1.0`, and RxJS `^6.5.3 || ^7.4.0`. This project pins the Node 24 line in `.nvmrc`.

## Run the frontend

```bash
cd veripath-frontend
nvm install
nvm use
npm install
npm start
```

Open http://localhost:4200.

## Run the backend

Set environment variables (see `.env.example`), then:

```bash
cd veripath-backend
mvn spring-boot:run
```

The starter exposes only a minimal health endpoint at `GET /api/v1/health`. Business APIs remain unimplemented until their implementation phase.

## Configuration

Never commit real credentials. Configure the following environment variables in your local shell or deployment platform:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `APP_CORS_ALLOWED_ORIGINS`

See `.env.example` for safe placeholders.

## Project status

This is Phase 3 – Project Setup scaffolding. It is not a completed application. Authentication, domain APIs, database migrations/entities, ML detection, reporting, and UI features are intentionally not implemented yet.
