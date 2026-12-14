# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Spring Boot 3.3 / Java 21 REST API for collaborative "time capsules" (Maven, JPA, MySQL 8.4, Lombok, springdoc). It is **deliberately unauthenticated**: no login, tokens, passwords, or security filters. Callers pass `ownerId` / `createdByUserId` / `userId` explicitly; these IDs are for attribution only. Don't add auth unless asked (`TimeCapsuleApiIntegrationTest` asserts that endpoints need no credentials and that OpenAPI declares no security scheme).

## Commands

```bash
mvn test                                   # all tests (H2 in MySQL mode, via src/test/resources/application.yml)
mvn test -Dtest=ThreeTierArchitectureTest  # single test class
mvn test -Dtest=TimeCapsuleApiIntegrationTest#publicEndpointsNeedNoCredentialsAndOpenApiDeclaresNoSecurityScheme
mvn spring-boot:run                        # run locally (see profile note below)

make up / down / reset / logs / ps         # Docker Compose: API + MySQL (reset drops the MySQL volume)
make test                                  # runs Maven tests inside the Docker build stage
```

**Run profiles:** `pom.xml` configures `spring-boot-maven-plugin` to always activate the `local` profile. So `mvn spring-boot:run` listens on **8081** and targets a MySQL on `localhost:3306` (`application-local.yml`), even though the README says 8080. The Docker `api` container uses 8080. The local `.env` maps the Compose MySQL to host port **3307**, so it doesn't clash with a natively installed MySQL. Override either with `SERVER_PORT` / `DB_URL` / `DB_USERNAME` / `DB_PASSWORD`.

Swagger UI: `/swagger-ui/index.html`. Health: `/actuator/health`.

Schema is managed by Hibernate `ddl-auto=update` (no migrations). Tests use `create-drop` and disable demo seeding.

## Architecture

There are three tiers under `com.kapil.timecapsule`, and **ArchUnit enforces the boundaries** (`ThreeTierArchitectureTest`):

- `presentation` (controllers, `GlobalExceptionHandler`): must not depend on anything in `..data..`. Controllers may use only `business.service` interfaces, not `business.service.impl`.
- `business`: `dto` (records grouped as nested types in `*Dtos` holder classes), `service` interfaces, `service.impl` (transactions and all domain logic), and `exception`.
- `data` (`entity`, `repository`): must not depend on business or presentation.
- `config`: the composition root (OpenAPI, `DataInitializer` demo seeding controlled by `app.seed-demo-data`).

Gotcha: the DTOs import enums from `data.entity.Enums`. This is fine for DTOs, but a controller that directly references an enum type (for example as a `@RequestParam` type) breaks the presentation→data rule. Accept a String or a DTO-wrapped value instead, or move the enum.

Cross-cutting patterns in `business.service.impl`:
- Service impls are `@Transactional(readOnly = true)` at class level. Mutating methods add `@Transactional`.
- `LookupService` (package-private) is the shared find-or-throw for `User` and `Capsule`, and throws `ResourceNotFoundException`.
- `AuditService.log(capsule, user, action, details)` writes an `AuditLog` row for every state change. Follow this when adding mutations. Capsule audit history is exposed through the capsules API.
- Notifications are produced through the `business.service.NotificationPublisher` port, which `NotificationServiceImpl` implements, not by calling the repository directly.
- Exception mapping: `ResourceNotFoundException` → 404. `BusinessException`, `IllegalArgumentException`, and `IllegalStateException` → 400. Bean Validation errors → 400 with per-field map. Anything else → 500. All errors use the `ApiError` body.

## Domain rules

- Capsule lifecycle is `DRAFT → LOCKED → UNLOCKED → ARCHIVED`, and a locked capsule can be reopened to DRAFT. Only DRAFT capsules (and their rules and content) can be modified. Locking requires at least one unlock rule. Content can't be read while LOCKED. `Capsule` has `@Version` optimistic locking.
- Unlock rules (`DATE`, `MEMBER_APPROVAL`, `CONTENT_COUNT`, `MANUAL`) combine with **AND** semantics. `CONTENT_COUNT` counts only non-hidden content. Approvals are accepted only while LOCKED.
- `UnlockRuleServiceImpl.evaluateAndUnlock` is the single unlock path. It is called after an approval or a manual-rule change, by `POST .../rules/evaluate`, and by the `@Scheduled` `scanLocked()` job (every `app.unlock-scan-ms`, default 60s). On unlock it audits and notifies the owner and accepted members.
