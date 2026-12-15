# AI Articulation Coach — Backend

## Project overview
The backend provides the AI Articulation Coach proof-of-concept APIs and persistence for test-user authentication, learner-owned exercises and sessions, Tavus conversations, transcripts, and OpenAI-based assessments.

## Repository responsibilities
- This repository is the canonical home for shared architecture and owns **POC-01 Project foundation**, **POC-02 Authentication and learner management**, **POC-03 Exercise and session management**, **POC-04 Tavus integration**, **POC-05 Transcript and assessment**, and **POC-08 Testing and evaluation**.
- The frontend repository owns **POC-06 Frontend learner experience** and **POC-07 Mobile feasibility**.
- POC-08 includes cross-repository integration testing of the complete learner journey.

## Technology stack
- Java 21 and Spring Boot
- PostgreSQL with Flyway database migrations
- Tavus for avatar conversations; keep provider credentials on the backend
- OpenAI-based, transcript-first assessment
- Authentication: simple test-user authentication for this POC
- Recording policy: off; no conversation recordings should be requested or persisted

## Related repositories and project
- Frontend: [ai_articulation_coach_frontend](https://github.com/deolinjaffens/ai_articulation_coach_frontend)
- GitHub Projects workspace: [deolinjaffens Projects](https://github.com/users/deolinjaffens/projects) — the unified **AI Articulation Coach – POC** board is pending creation because this session lacks Projects access. Replace this with the board URL when created.

## Local development
This repository currently contains only its README and `.gitignore`; no Maven/Gradle build, Spring Boot source, Docker Compose file, or migrations are present, so a verified run command is not yet available. The intended development stack is Java 21, Spring Boot, PostgreSQL, and Flyway. Add local setup/run commands alongside the application scaffold, use environment-specific configuration for credentials, and never commit Tavus/OpenAI secrets.

## Project management
The two repositories share POC task identifiers **POC-001 through POC-078**. Each identifier has one implementation issue in the repository responsible for that work, and each issue links to its canonical epic. This repository owns POC-01–05 and POC-08; the frontend repository owns POC-06 and POC-07. Cross-repository blockers are linked directly in issue descriptions; shared work has one primary issue and links to participating implementation issues. Use the `frontend`, `backend`, `shared`, `P0`, `P1`, and `testing` labels consistently. The mobile effort is feasibility-only and must not delay web delivery. Transcript-based assessment must function independently of audio feasibility.
