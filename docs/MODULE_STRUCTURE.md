# VERIPATH – Module Structure

**Version:** 2.0

## 1. Frontend Modules

### Core
- Authentication services.
- HTTP interceptors.
- Route guards.
- Global error handling.
- Application configuration.

### Shared
- Reusable UI components.
- Layout components.
- Form controls.
- Loading and error states.
- Shared DTOs and interfaces.

### Authentication
- Google Sign-In.
- Login state.
- Logout.
- Current-user retrieval.

### Dashboard
- Scan statistics.
- Risk distribution.
- Recent scan list.

### Job Detection
- Synthetic job text input.
- Client-side validation.
- Detection API integration.
- Loading, success and failure states.

### Scholarship Detection
- Synthetic scholarship text input.
- Client-side validation.
- Detection API integration.
- Loading, success and failure states.

### Results
- Classification display.
- Heuristic risk score.
- Risk indicator list.
- Evidence excerpts.
- AI explanation.
- Provider metadata.

### Scan History
- Paginated history.
- Filtering and search.
- Scan details.
- Scan deletion.

### Profile and Settings
- User profile.
- Editable full name.
- Theme preference.

### Reports
- Existing report features and supported download workflow.

## 2. Backend Modules

### config
Application and infrastructure configuration.

### security
Google authentication, session security, CSRF, CORS and access control.

### controller
REST endpoint definitions.

### dto
Typed request and response contracts.

### entity
JPA entities and enumerations.

### repository
Spring Data JPA repositories.

### service
Application and business logic.

### provider.gemini
Gemini API adapter and provider-specific request/response mapping.

### detection
Detection orchestration, prompt construction, output validation and evidence validation.

### exception
Centralized API error handling.

### validation
Request and model-response validation.

## 3. Gemini Detection Components

- GeminiClient: communicates with the configured provider endpoint.
- GeminiRequestFactory: builds provider requests.
- DetectionPromptFactory: creates constrained detection prompts.
- GeminiResponseParser: parses structured response.
- DetectionOutputValidator: validates schema, enums and bounds.
- EvidenceValidator: verifies excerpts against original submitted text.
- DetectionOrchestrator: coordinates the full workflow.

These components must not contain training or local model inference logic.

## 4. Database Modules

- users
- scan_records
- detection_results
- risk_indicators
- ai_explanations
- user_preferences
- usage_records

## 5. Module Dependencies

Controllers depend on application services.

Application services depend on repositories and provider interfaces.

The detection orchestration service depends on the Gemini provider abstraction.

Repositories depend on JPA entities.

Frontend modules communicate with the backend only through typed REST APIs.

## 6. Engineering Rules

- Keep controllers thin.
- Keep provider-specific code inside the provider module.
- Do not expose provider credentials to the frontend.
- Use constructor injection.
- Use DTOs instead of exposing entities.
- Keep database access inside repositories.
- Test provider integration with mock HTTP responses.
- Preserve existing modules and their behaviour.