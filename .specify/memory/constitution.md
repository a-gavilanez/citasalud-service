<!--
  Sync Impact Report
  ==================
  Version change: N/A (initial) → 1.0.0

  Modified principles: None (initial creation — all 5 principles defined from scratch)

  Added sections:
  - Core Principles (I through V, fully defined)
  - Quality Standards
  - Development Workflow
  - Governance

  Removed sections: None

  Templates requiring updates:
  ✅ .specify/templates/plan-template.md — Constitution Check gates updated to reflect 5 principles
  ✅ .specify/templates/spec-template.md — BDD acceptance scenario format already aligned; note added
  ✅ .specify/templates/tasks-template.md — Test tasks marked MANDATORY per Principle II

  Follow-up TODOs: None — all placeholders resolved.
-->

# citasalud-service Constitution

## Core Principles

### I. Clean Architecture (NON-NEGOTIABLE)

The codebase MUST be structured following Robert C. Martin's Clean Architecture model.
Dependency rules are strictly enforced: outer layers depend on inner layers; inner layers
MUST NOT reference anything in outer layers.

- **Layers (inner to outer)**: Entities → Use Cases → Interface Adapters → Frameworks & Drivers.
- Domain entities and use cases MUST be framework-agnostic and infrastructure-agnostic.
- All infrastructure concerns (databases, HTTP, messaging) MUST be isolated behind interfaces
  defined in the use-case or domain layer.
- No Spring/JPA/database annotations are permitted inside the domain or use-case layer.
- Each layer MUST have its own package structure: `domain`, `application`, `infrastructure`, `interfaces`.
- Cross-layer communication MUST use DTOs or request/response objects; domain objects MUST NOT
  leak beyond the application layer.

**Rationale**: Decoupling business rules from infrastructure enables independent testability,
replaceability of frameworks, and long-term maintainability.

### II. BDD Testing Strategy (NON-NEGOTIABLE)

All functionality MUST be covered by tests written using Behavior-Driven Development (BDD)
semantics. Tests are NOT optional — they are a delivery prerequisite.

- **Unit tests**: MUST cover every use case, domain entity, and service class in isolation.
  Written with JUnit 5 + Mockito; scenarios expressed as `@DisplayName("Given … When … Then …")`.
- **Integration tests**: MUST verify the interaction between layers (e.g., repository ↔ database,
  use case ↔ repository). Use `@SpringBootTest` with a real or in-memory datastore (H2 / Testcontainers).
- **Functional / acceptance tests**: MUST validate end-to-end API behavior through the HTTP contract.
  Written using Cucumber + Gherkin (`.feature` files) with Given/When/Then steps mapped to
  Spring MockMvc or RestAssured calls.
- All three test types MUST be present before a feature branch can be merged.
- Test naming convention: `[ClassName]Test` (unit), `[ClassName]IT` (integration),
  `[FeatureName]Steps` + `.feature` file (functional).
- Tests MUST be written BEFORE the implementation (TDD Red-Green-Refactor within BDD scenarios).

**Rationale**: BDD bridges the gap between business requirements and automated verification,
ensuring acceptance criteria are executable and regression-proof.

### III. Good Programming Practices: SOLID, YAGNI, DRY (NON-NEGOTIABLE)

All production code MUST comply with the following principles:

**SOLID**
- **S** — Single Responsibility: Each class has exactly one reason to change.
- **O** — Open/Closed: Classes are open for extension, closed for modification.
- **L** — Liskov Substitution: Subtypes MUST be substitutable for their base types without
  altering program correctness.
- **I** — Interface Segregation: Clients MUST NOT depend on interfaces they do not use;
  prefer narrow, focused interfaces.
- **D** — Dependency Inversion: High-level modules MUST NOT depend on low-level modules;
  both MUST depend on abstractions.

**YAGNI (You Aren't Gonna Need It)**
- Implement only what is required by a current, confirmed user story.
- Speculative abstractions, generic frameworks, or "future-proof" boilerplate are PROHIBITED
  unless an explicit requirement exists.

**DRY (Don't Repeat Yourself)**
- Every piece of knowledge MUST have a single, authoritative representation in the codebase.
- Code duplication of more than 3 lines MUST be extracted into a shared utility, service, or
  base class. Duplication detected during code review blocks merge.

**Rationale**: These principles prevent over-engineering, reduce maintenance burden, and make
the codebase easier to reason about at any scale.

### IV. API First with OpenAPI (NON-NEGOTIABLE)

All HTTP APIs MUST be designed contract-first before any implementation begins.

- An OpenAPI 3.x specification (`openapi.yml`) MUST exist for every service and MUST be the
  single source of truth for the API surface.
- The `openapi.yml` contract MUST be committed to the repository under `src/main/resources/openapi/`
  and reviewed as part of the feature specification phase (before `/speckit-plan`).
- API server stubs and client models MUST be generated using `openapi-generator-maven-plugin`;
  hand-written controller signatures that duplicate the contract are PROHIBITED.
- Generated code lives under `target/generated-sources/` and is never edited manually.
- Any change to an API endpoint MUST start with a contract change (update `openapi.yml` first),
  followed by regeneration, followed by implementation.
- Breaking changes (removal/rename of fields, changed response codes) MUST be communicated
  via API versioning (`/v1/`, `/v2/`) and flagged in the PR description.

**Rationale**: Contract-first design forces explicit API negotiation before implementation,
prevents client/server drift, and enables parallel frontend/backend development.

### V. Quality Metrics & Coverage Gates (NON-NEGOTIABLE)

The following coverage thresholds are enforced by JaCoCo and MUST pass before any build
artifact is published or any PR is merged:

| Metric | Threshold | Scope |
|--------|-----------|-------|
| Line coverage per class | ≥ 80% | Every non-generated class |
| Branch coverage per class | ≥ 80% | Every non-generated class |
| Global line coverage | ≥ 80% | Entire module (excluding generated sources) |
| Global branch coverage | ≥ 80% | Entire module (excluding generated sources) |

- JaCoCo MUST be configured in `pom.xml` with a `check` goal bound to the `verify` phase.
- The `prepare-agent` goal MUST instrument all test phases (unit + integration).
- Generated sources (`target/generated-sources/`) MUST be excluded from coverage analysis.
- HTML and XML reports MUST be generated at `target/site/jacoco/` after every build.
- A build that fails any coverage threshold MUST NOT proceed to the package or deploy phase.
- Coverage reports MUST be included in pull request artifacts for reviewer inspection.

**Rationale**: Enforced coverage thresholds guarantee that the BDD test mandate (Principle II)
is actually met, not just aspirational.

## Quality Standards

The following quality gates apply to every feature delivery:

- **Static analysis**: Checkstyle and SpotBugs MUST pass with zero critical violations.
- **Dependency hygiene**: No snapshot dependencies in production profiles; all dependencies
  MUST declare an explicit version in `pom.xml` or a parent BOM.
- **Security**: OWASP Dependency-Check MUST run in the CI pipeline; HIGH/CRITICAL CVEs block merge.
- **Documentation**: Every public use-case class and interface in the domain/application layers
  MUST have a single-sentence Javadoc describing its responsibility (no more, no less).
- **Generated code**: `openapi-generator` output is always regenerated from the contract;
  checked-in diffs to generated files are a merge blocker.

## Development Workflow

1. **Specify** — Write or update the OpenAPI contract (`openapi.yml`) and feature spec (`spec.md`)
   with BDD acceptance scenarios. Both MUST be reviewed before implementation begins.
2. **Plan** — Run `/speckit-plan`. Constitution Check MUST pass all 5 gates before Phase 0.
3. **Test first** — Write failing BDD unit, integration, and functional tests (`/speckit-tasks`
   marks test tasks as mandatory, not optional).
4. **Implement** — Generate API stubs from contract, implement use cases and adapters.
5. **Verify** — Run `mvn verify`; JaCoCo coverage gates MUST pass; all tests green.
6. **Review** — PR submitted; reviewer checks Constitution compliance checklist (see Governance).
7. **Merge** — Only after all gates pass and at least one approval.

## Governance

- This Constitution supersedes all other coding guidelines, verbal agreements, and framework
  defaults. When a conflict exists, the Constitution wins.
- **Amendment procedure**: Any team member may propose an amendment by opening a PR that updates
  this file. Amendments require: (a) written rationale, (b) impact assessment on existing code,
  (c) migration plan if existing code violates the new rule, and (d) at least two approvals.
- **Versioning policy**: MAJOR for principle removals/redefinitions; MINOR for new principles
  or expanded guidance; PATCH for clarifications and wording fixes.
- **Compliance review**: Every PR description MUST include a Constitution Compliance Checklist
  confirming adherence to all 5 principles. Non-compliant PRs are rejected until resolved.
- **Runtime guidance**: Refer to `.specify/memory/constitution.md` as the authoritative source
  during all `/speckit-*` command executions.

**Version**: 1.0.0 | **Ratified**: 2026-07-05 | **Last Amended**: 2026-07-05
