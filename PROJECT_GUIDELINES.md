# Fake Job Offer & Scholarship Detection System
## Master Project Development Guidelines

**Project Name:** Fake Job Offer & Scholarship Detection System  
**Repository:** `fake-job-scholarship-detection`  
**Document Type:** Master Development Rules and Technical Guidelines  
**Development Approach:** Secure, Modular, Responsive, User-Centric and Zero-Cost  
**Status:** Mandatory Project Instructions

---

# 1. PROJECT PURPOSE

Develop a modern, intelligent and secure web application that helps users identify potentially fraudulent job offers and scholarship announcements.

The application must analyse submitted job descriptions, scholarship details, URLs and supported documents to identify suspicious patterns and provide understandable risk assessments.

The platform must be publicly deployed, but its detection services must only be accessible to authenticated users.

The application must be developed as a complete, independently maintained GitHub project.

The final product must look and behave like a professional software product rather than a basic academic demonstration.

# 2. STRICT TECHNOLOGY REQUIREMENTS

The following technology stack is selected for this project.

## Frontend

- Language: TypeScript
- Framework: Angular
- UI Components: Angular Material
- Styling: SCSS
- Data Visualization: Chart.js
- Animations: Angular Animations and CSS animations

## Backend

- Language: Java
- Framework: Spring Boot
- Security: Spring Security
- Authentication: Google OAuth 2.0
- API: Spring REST APIs
- ORM: Spring Data JPA
- Validation: Jakarta Bean Validation
- Build Tool: Maven

## Database

- PostgreSQL
- Neon PostgreSQL Free Tier

## Machine Learning

- Java-compatible ML implementation.
- Evaluate Smile or another suitable Java ML library.
- Implement text preprocessing, feature extraction and classification.
- No Python runtime or Python-based backend dependencies.

## Deployment

- Frontend: Cloudflare Pages or a compatible free Cloudflare hosting option.
- Backend: Render Free using Docker.
- Database: Neon Free Tier.
- Source Control: GitHub.

## Strict Restrictions

The following must NOT be introduced into this project:

- Python
- Flask
- Django
- FastAPI
- React
- Node.js backend
- Paid hosting services
- Paid database services
- Paid authentication services
- Mandatory paid AI APIs
- Unnecessary frameworks or dependencies

Do not change the selected frontend or backend framework without explicit approval.

If a selected technology creates a technical or deployment limitation, explain the problem and propose alternatives before changing the architecture.

# 3. ZERO-COST DEVELOPMENT POLICY

The entire project must be designed around free-tier services.

Mandatory requirements:

1. Use free development tools.
2. Use free hosting plans.
3. Use free database allowances.
4. Use Google OAuth without paid authentication dependencies.
5. Use an AI API only when an available free quota is sufficient.
6. Provide a working ML-only fallback when the AI API is unavailable.
7. Avoid services that automatically create paid usage.
8. Do not require paid domains.
9. Use free provider subdomains.
10. Monitor storage, API requests, compute usage and deployment limits.

Never assume that a service is free permanently.

Before integrating an external service, verify its current free-tier limitations.

If a feature cannot be implemented without payment, clearly explain the limitation and suggest a free alternative.

Do not silently introduce a paid dependency.

# 4. STRICT DEVELOPMENT RULES

These rules apply throughout the entire project.

## 4.1 Follow the Approved Architecture

- Follow the approved architecture and folder structure.
- Maintain clear frontend/backend separation.
- Use modular and reusable components.
- Keep business logic separate from controllers.
- Avoid unnecessary code duplication.
- Maintain consistent naming conventions.
- Follow SOLID principles where appropriate.
- Follow DRY and KISS principles.
- Use appropriate design patterns.
- Keep code readable and maintainable.

## 4.2 No Unapproved Changes

Never change:

- Programming languages.
- Frameworks.
- Database technology.
- Authentication architecture.
- Approved modules.
- API contracts.
- Existing workflows.
- Database schema.
- Project folder structure.

without first explaining the reason and receiving approval.

Do not remove existing functionality while implementing a new feature.

Do not replace working implementations without technical justification.

## 4.3 Complete Implementation Only

Never provide:

- Pseudocode as a completed implementation.
- Empty methods.
- Placeholder business logic.
- Fake API responses.
- Hardcoded authentication results.
- Static detection results presented as real ML predictions.
- Unimplemented buttons.
- Incomplete backend endpoints.
- Mock data presented as live database data.

When implementing a feature, complete all necessary layers:

1. Frontend UI.
2. Frontend validation.
3. API integration.
4. Backend controller.
5. Service/business logic.
6. Data access.
7. Database integration.
8. Authentication and authorization.
9. Error handling.
10. Testing.

If any layer is intentionally postponed, clearly identify it as incomplete.

# 5. UI/UX DESIGN PRINCIPLES

The interface must be visually attractive, modern, consistent and easy to use.

The application must not look like a default Angular Material template.

## 5.1 Design Direction

Use a modern SaaS security dashboard design.

The visual experience should communicate:

- Trust.
- Security.
- Intelligence.
- Clarity.
- Professionalism.
- Simplicity.

Use a consistent design system throughout the application.

## 5.2 Layout Requirements

- Responsive sidebar navigation.
- Professional top navigation.
- Consistent page headers.
- Clear content hierarchy.
- Proper spacing and alignment.
- Consistent cards and panels.
- Clear typography.
- Readable forms.
- Attractive charts.
- Consistent icon usage.
- Responsive tables.
- Proper empty states.

Avoid unnecessarily crowded interfaces.

## 5.3 Design Consistency

Create reusable design tokens for:

- Primary colours.
- Secondary colours.
- Background colours.
- Text colours.
- Border colours.
- Shadows.
- Border radius.
- Spacing.
- Typography.
- Animation duration.
- Component dimensions.

Do not use arbitrary colours or inconsistent spacing across pages.

## 5.4 Visual Quality

Every page must be designed intentionally.

Avoid:

- Plain unstyled forms.
- Excessive gradients.
- Random colour combinations.
- Too many shadows.
- Inconsistent border radii.
- Excessive animations.
- Oversized headings.
- Unnecessary decorative elements.
- Default browser controls where polished alternatives are appropriate.

Use visual hierarchy to make important information easy to identify.

# 6. DARK AND LIGHT THEMES

The application must support both Dark Mode and Light Mode.

Mandatory features:

1. Theme toggle.
2. Consistent theme across every page.
3. Theme-aware charts.
4. Theme-aware forms.
5. Theme-aware dialogs.
6. Theme-aware navigation.
7. Theme-aware tables.
8. Theme-aware notifications.
9. Persistent theme preference.
10. System theme preference support where practical.

Use centralized theme variables.

Never implement dark mode only for the dashboard.

Every newly developed page and component must support both themes.

Check text contrast, accessibility and component visibility in both modes.

# 7. ANIMATION AND INTERACTION REQUIREMENTS

The application must feel smooth and responsive.

Use meaningful animations for:

- Page transitions.
- Sidebar interactions.
- Dropdowns.
- Dialog openings.
- Notifications.
- Buttons.
- Card hover effects.
- Loading indicators.
- Dashboard statistics.
- Detection result presentation.
- Theme switching.
- Navigation interactions.

Animation rules:

- Prefer smooth transitions.
- Avoid unnecessary motion.
- Avoid animations that delay user actions.
- Avoid layout shifts.
- Avoid excessive CPU/GPU usage.
- Respect reduced-motion preferences.
- Keep animations consistent throughout the application.

Use CSS transforms and opacity where practical.

Animations must enhance usability, not reduce performance.

# 8. RESPONSIVE DESIGN

Every page must support:

- Desktop.
- Laptop.
- Tablet.
- Mobile.

Mandatory checks:

- No horizontal overflow.
- Responsive navigation.
- Responsive cards.
- Responsive tables.
- Proper form layouts.
- Readable text.
- Touch-friendly controls.
- Appropriate mobile spacing.
- Responsive charts.

Never consider a page complete after checking desktop alone.

# 9. FRONTEND ENGINEERING RULES

## Angular Standards

- Use standalone components where appropriate.
- Use Angular routing.
- Use lazy loading for major feature areas.
- Use services for shared business logic.
- Use typed interfaces and models.
- Use reactive forms for complex forms.
- Use HTTP interceptors where appropriate.
- Use route guards.
- Use centralized error handling.
- Use environment-based configuration.
- Avoid unnecessary subscriptions and memory leaks.
- Use appropriate Angular change detection and performance optimizations.

## Frontend Security

- Never store API secrets in frontend code.
- Never trust frontend authentication alone.
- Never rely on route guards as backend security.
- Validate user input before submitting.
- Handle expired authentication tokens.
- Avoid unsafe HTML rendering.
- Prevent accidental duplicate submissions.
- Handle network failures gracefully.

## UI States

Every page that loads dynamic data must support:

1. Loading state.
2. Success state.
3. Empty state.
4. Error state.
5. Unauthorized state.
6. Network failure state.
7. Retry action where appropriate.

Never leave a blank screen when an API fails.

# 10. BACKEND ENGINEERING RULES

## Spring Boot Standards

Use a modular layered architecture.

Recommended layers:

- Controller
- Service
- Repository
- Entity
- DTO
- Mapper
- Security
- Configuration
- Exception
- Validation

Controllers must not contain complex business logic.

Service classes must handle application business rules.

Repositories must handle database operations.

DTOs must be used to control API request and response structures.

Use transactions where necessary.

## API Standards

- Follow REST principles.
- Use appropriate HTTP methods.
- Use meaningful endpoint names.
- Return consistent response structures.
- Use correct HTTP status codes.
- Validate all incoming requests.
- Implement pagination where necessary.
- Implement sorting and filtering where appropriate.
- Document APIs.
- Avoid exposing internal exceptions.
- Add request timeouts where appropriate.

## Backend Logic Completeness

For every feature, consider all possible scenarios.

Do not implement only the successful path.

Evaluate:

- Valid input.
- Invalid input.
- Missing input.
- Empty input.
- Duplicate requests.
- Unauthorized requests.
- Forbidden requests.
- Expired authentication.
- Non-existent records.
- Deleted records.
- Database connection failures.
- Database constraint violations.
- External API failures.
- Timeouts.
- Rate-limit violations.
- Concurrent requests.
- Unexpected server errors.

Implement appropriate handling for every relevant scenario.

Do not add meaningless complexity. Implement logic based on actual business requirements.

# 11. GOOGLE AUTHENTICATION AND AUTHORIZATION

Google Sign-In is mandatory.

The application must not allow anonymous users to access detection functionality.

Requirements:

1. Google account authentication.
2. Backend verification of Google identity tokens.
3. Secure application session or token management.
4. Protected frontend routes.
5. Protected backend endpoints.
6. User-specific data access.
7. Secure sign-out.
8. Expired session handling.
9. Unauthorized request handling.
10. Authentication error handling.

The backend must independently verify authentication.

Never trust a user ID supplied directly by the frontend.

Derive the authenticated user identity from the verified security context.

Users must only be able to access their own scan records.

Do not implement public access to detection endpoints.

# 12. MACHINE LEARNING DETECTION ENGINE

The detection engine must identify potentially fraudulent job offers and scholarship announcements.

Separate detection categories:

- Job Offer Detection.
- Scholarship Detection.

The system should evaluate relevant indicators such as:

- Unrealistic salary promises.
- Guaranteed selection.
- Registration fee demands.
- Advance payment requests.
- Suspicious contact information.
- Unverified organizations.
- Misleading company claims.
- Unusual application links.
- Pressure tactics.
- Missing eligibility information.
- Poorly structured announcements.
- Suspicious financial requests.

These indicators must not be treated as definitive proof of fraud.

## ML Requirements

- Data collection and documentation.
- Data cleaning.
- Text preprocessing.
- Feature extraction.
- Model training.
- Model evaluation.
- Model versioning.
- Prediction confidence.
- Classification results.
- Model performance reporting.

Use suitable evaluation metrics:

- Accuracy.
- Precision.
- Recall.
- F1-score.
- Confusion matrix.

Pay particular attention to false negatives and false positives.

Never claim that a model is 100% accurate.

Do not fabricate training metrics or test results.

Keep training datasets, model artifacts and evaluation reports version-controlled or documented appropriately.

The application must distinguish between:

- Model prediction.
- Risk assessment.
- Verified fraud evidence.

These are not interchangeable.

# 13. AI API INTEGRATION

The project may integrate an external AI API for additional analysis.

AI responsibilities may include:

- Explaining suspicious indicators.
- Summarizing risk factors.
- Identifying missing information.
- Generating understandable recommendations.
- Explaining ML predictions.

The AI must not replace the core ML detection engine.

Mandatory rules:

1. API keys must remain on the backend.
2. Never expose secrets in frontend code.
3. Use environment variables.
4. Set request timeouts.
5. Limit input size.
6. Limit output tokens where supported.
7. Apply rate limits.
8. Handle quota exhaustion.
9. Handle API errors.
10. Provide ML-only fallback.
11. Monitor usage.
12. Avoid unnecessary API calls.

Do not send sensitive user information to external AI providers without a clearly defined need and appropriate disclosure.

AI-generated explanations must not be represented as independently verified facts.

# 14. CORE APPLICATION MODULES

The following modules are proposed for the project.

## Module 1: Authentication

- Google Sign-In.
- User profile.
- Session management.
- Sign-out.

## Module 2: Dashboard

- Total scans.
- Job offer analysis statistics.
- Scholarship analysis statistics.
- Risk distribution.
- Recent activity.
- User usage information.

## Module 3: Job Offer Detection

- Text input.
- URL input.
- Document upload.
- ML classification.
- Risk analysis.
- AI explanation.

## Module 4: Scholarship Detection

- Scholarship description analysis.
- Eligibility information analysis.
- Application URL analysis.
- Suspicious payment detection.
- Risk explanation.

## Module 5: Result Analysis

- Classification.
- Risk score.
- Confidence information.
- Suspicious indicators.
- Explanation.
- Recommendations.

## Module 6: Scan History

- User-specific history.
- Search.
- Filtering.
- Sorting.
- Pagination.
- Result details.
- Delete history.

## Module 7: Reports

- Downloadable reports.
- PDF export.
- Individual scan report.
- Analysis summary.

## Module 8: Profile and Settings

- User information.
- Theme preferences.
- Account settings.
- Usage information.
- Sign-out.

## Module 9: Security and Usage Management

- Request rate limiting.
- API usage limits.
- Input validation.
- Authentication verification.
- Error monitoring.
- Abuse prevention.

Additional modules may be proposed when they provide genuine value.

# 15. FILE UPLOAD AND DOCUMENT PROCESSING

If document analysis is implemented, support only explicitly approved file formats.

Requirements:

- Validate file extensions.
- Validate MIME types.
- Set maximum file size.
- Reject unsupported formats.
- Validate file contents.
- Prevent unsafe file handling.
- Apply upload timeouts.
- Extract text safely.
- Handle corrupted documents.
- Delete temporary files.
- Avoid storing unnecessary uploaded documents.

For OCR, use a free, locally executable library if practical.

Never execute uploaded files.

# 16. DATABASE DESIGN RULES

Use PostgreSQL with properly structured relational tables.

Potential entities:

- Users.
- Scan Records.
- Detection Results.
- Risk Indicators.
- AI Explanations.
- User Preferences.
- Usage Records.

Database requirements:

- Primary keys.
- Foreign keys.
- Unique constraints.
- Appropriate indexes.
- Timestamps.
- Referential integrity.
- Data validation.
- Secure queries.
- Pagination.
- Transaction management.

Use database migrations.

Never modify production schema manually without documenting the change.

Users must not access other users' records.

# 17. SECURITY REQUIREMENTS

Security must be considered during every development phase.

Implement appropriate protections for:

- SQL injection.
- Cross-site scripting.
- Cross-site request forgery.
- Broken access control.
- Authentication bypass.
- Insecure file uploads.
- API abuse.
- Excessive requests.
- Secret exposure.
- Sensitive data leakage.
- Improper error disclosure.

Additional rules:

- Use HTTPS in deployment.
- Configure CORS restrictively.
- Keep dependencies updated.
- Never commit secrets.
- Use `.env.example` without actual secrets.
- Add sensitive files to `.gitignore`.
- Validate all external input.
- Protect administrative functions.
- Avoid unnecessary personal data collection.

CORS is not an authentication or authorization mechanism.

# 18. PERFORMANCE REQUIREMENTS

The application must be fast and efficient.

Frontend:

- Lazy load feature routes.
- Optimize images.
- Avoid unnecessary component rendering.
- Reduce unnecessary API calls.
- Use pagination.
- Avoid oversized dependencies.
- Optimize bundle size.

Backend:

- Use efficient database queries.
- Add appropriate indexes.
- Avoid N+1 queries.
- Set request timeouts.
- Avoid blocking operations where practical.
- Reuse HTTP clients appropriately.
- Limit expensive processing.
- Handle concurrent requests safely.

ML:

- Load model artifacts efficiently.
- Avoid unnecessary model retraining.
- Keep prediction operations lightweight.
- Avoid blocking API requests with expensive work where asynchronous processing is appropriate.

Performance must be tested on realistic low-resource deployment configurations.

# 19. TESTING REQUIREMENTS

Testing is mandatory.

## Frontend Testing

- Component tests.
- Form validation tests.
- Routing tests.
- Theme tests.
- Authentication tests.
- API integration tests.
- Responsive UI checks.

## Backend Testing

- Controller tests.
- Service tests.
- Repository tests.
- Authentication tests.
- Authorization tests.
- Validation tests.
- Exception handling tests.
- Integration tests.

## ML Testing

- Training/validation/test separation.
- Data leakage checks.
- Classification metrics.
- False-positive analysis.
- False-negative analysis.
- Prediction tests.

## End-to-End Testing

Test complete user workflows:

1. Open the application.
2. Sign in with Google.
3. Access the dashboard.
4. Submit a job offer.
5. View the result.
6. Submit a scholarship.
7. View the result.
8. Open scan history.
9. Download a report.
10. Change the theme.
11. Sign out.
12. Verify protected access is denied.

Also test invalid and unauthorized scenarios.

Never mark an untested feature as fully completed.

# 20. ACCESSIBILITY

Follow practical WCAG accessibility principles.

- Use semantic HTML.
- Maintain sufficient colour contrast.
- Support keyboard navigation.
- Provide visible focus states.
- Label form controls.
- Provide meaningful error messages.
- Use accessible dialogs.
- Support screen readers where practical.
- Respect reduced-motion preferences.

Do not rely on colour alone to communicate risk levels.

# 21. DOCUMENTATION

Maintain the following documentation:

- README.md
- PROJECT_GUIDELINES.md
- SRS.md
- ARCHITECTURE.md
- DATABASE_DESIGN.md
- API_DOCUMENTATION.md
- SECURITY.md
- DEPLOYMENT.md
- TESTING.md
- CHANGELOG.md

Documentation must reflect the actual implementation.

Never document an unimplemented feature as completed.

# 22. GITHUB AND VERSION CONTROL

Use a clean GitHub repository.

Requirements:

- Meaningful commit messages.
- Feature-based branches where appropriate.
- Proper `.gitignore`.
- README with setup instructions.
- No secrets in commits.
- Document environment variables.
- Keep dependencies documented.
- Avoid committing generated build folders.
- Keep repository structure organized.

Every major implementation stage must be committed after successful testing.

# 23. DEPLOYMENT REQUIREMENTS

Before deployment:

- Build frontend successfully.
- Build backend successfully.
- Run all relevant tests.
- Verify database connectivity.
- Verify Google OAuth configuration.
- Verify production environment variables.
- Verify CORS configuration.
- Verify API endpoints.
- Verify authentication.
- Verify protected access.
- Verify error handling.

Deployment must use free-tier-compatible configuration.

Account for:

- Backend sleep behaviour.
- Cold starts.
- Memory limits.
- Build time limits.
- Database compute limits.
- Storage limits.
- External API quotas.

Never assume a local development setup will automatically work in production.

Provide complete setup and deployment instructions.

# 24. RESPONSE-BY-RESPONSE DEVELOPMENT AUDIT

**This is one of the most important rules in the entire project.**

Every assistant response related to this project must be audited against this document.

Before responding, internally verify the following:

## A. Requirement Audit

- Does the response follow the approved requirements?
- Does it preserve the selected technology stack?
- Does it respect the zero-cost policy?
- Does it preserve existing functionality?
- Does it avoid unapproved architectural changes?

## B. Technical Audit

- Is the suggested implementation technically valid?
- Are the dependencies compatible?
- Are the APIs and methods correct?
- Are the necessary files included?
- Are database changes considered?
- Are security implications addressed?

## C. UI/UX Audit

- Does the proposed UI follow the design system?
- Is it responsive?
- Does it support Dark and Light themes?
- Are animations smooth and meaningful?
- Are loading, empty, success and error states considered?
- Are accessibility requirements considered?

## D. Backend Logic Audit

- Are all relevant business scenarios covered?
- Is authentication enforced?
- Is authorization enforced?
- Is input validation implemented?
- Are errors handled?
- Are database operations considered?
- Are external API failures handled?
- Are rate limits considered?

## E. Quality Audit

- Is the solution complete?
- Is the code maintainable?
- Are tests included?
- Are edge cases considered?
- Is documentation updated?
- Are deployment requirements respected?

### Mandatory Response Rules

1. Never skip the audit.
2. Never claim a feature is complete when it is not.
3. Identify missing requirements.
4. Identify assumptions explicitly.
5. Explain technical limitations honestly.
6. Correct mistakes before proceeding.
7. Do not introduce unrelated changes.
8. Do not silently simplify requirements.
9. Provide complete code when implementation is requested.
10. Maintain consistency with previous approved decisions.

If a requested implementation conflicts with these guidelines, stop and explain the conflict before implementing it.

# 25. IMPLEMENTATION WORKFLOW

Follow this sequence.

**Phase 1 – Planning**
- Confirm requirements.
- Prepare SRS.
- Finalize architecture.
- Define modules.
- Design database.
- Finalize API contracts.

**Phase 2 – Design**
- Establish design system.
- Prepare page layouts.
- Define typography and colours.
- Design Dark and Light themes.
- Define responsive behaviour.
- Define animations and interactions.

**Phase 3 – Project Setup**
- Create GitHub repository.
- Configure Angular.
- Configure Spring Boot.
- Configure PostgreSQL.
- Configure environment variables.
- Establish development workflow.

**Phase 4 – Backend**
- Database entities.
- Repositories.
- Services.
- Controllers.
- Authentication.
- Authorization.
- Validation.
- Exception handling.

**Phase 5 – Frontend**
- Shared components.
- Navigation.
- Authentication screens.
- Dashboard.
- Detection screens.
- Results.
- History.
- Reports.
- Settings.

**Phase 6 – Detection Engine**
- Dataset preparation.
- Text preprocessing.
- Feature extraction.
- ML training.
- Model evaluation.
- Prediction API.
- AI API integration.
- Fallback handling.

**Phase 7 – Integration**
- Connect frontend and backend.
- Integrate Google Sign-In.
- Integrate detection APIs.
- Integrate database.
- Test complete workflows.

**Phase 8 – Quality Assurance**
- Functional testing.
- Security testing.
- Responsive testing.
- Performance testing.
- UI/UX audit.
- Bug fixing.

**Phase 9 – Deployment**
- Configure production environment.
- Deploy frontend.
- Deploy backend.
- Connect database.
- Configure OAuth.
- Test production APIs.
- Verify live application.

**Phase 10 – Documentation and Release**
- Update README.
- Update API documentation.
- Add screenshots.
- Document setup.
- Document deployment.
- Create final release.

# 26. DEFINITION OF DONE

A feature is complete only when:

- Frontend is implemented.
- Backend logic is implemented.
- Database integration works where required.
- Authentication and authorization work.
- Validation works.
- Error handling works.
- Loading and empty states work.
- Dark and Light themes work.
- Responsive behaviour is verified.
- Relevant tests pass.
- Documentation is updated.
- No critical known issue remains.

A successful local build alone does not mean the feature is complete.

# 27. FINAL PROJECT QUALITY EXPECTATIONS

The final application must be:

- Visually attractive.
- Professionally designed.
- Fully responsive.
- Smooth and interactive.
- Fast and lightweight.
- Secure.
- Modular.
- Maintainable.
- Properly documented.
- Free-tier deployable.
- Functional in real usage scenarios.

Most importantly, the system must provide honest and explainable results.

It must never claim an offer is definitely fraudulent based only on an ML prediction or AI-generated explanation.

Use wording such as:

- Likely Suspicious.
- Potentially Risky.
- No Major Risk Indicators Detected.
- Unable to Determine.

Always explain that automated detection is an assessment, not a guarantee.

---

# FINAL MASTER INSTRUCTION

Treat this document as the mandatory source of truth for the entire project.

Follow these guidelines strictly in every planning, coding, debugging, testing, design and deployment task.

Before every response, perform the Response-by-Response Development Audit.

Before every implementation, evaluate the impact on the approved architecture, existing modules, UI design system, backend logic, security and deployment.

Do not sacrifice quality for speed.

Do not sacrifice security for convenience.

Do not sacrifice UI quality for functionality.

Do not introduce paid dependencies.

Do not invent implementation details or test results.

When a requirement is unclear, ask for clarification instead of making a major assumption.

When a task is complete, explain what was implemented, which files were changed, how to run it, how to test it and what remains.

**The objective is to build a professional, secure, attractive, smooth, intelligent and genuinely usable software product while strictly maintaining the approved technology stack and zero-cost development policy.**