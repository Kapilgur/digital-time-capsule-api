# Three-Tier Architecture

This is one Spring Boot deployment with three explicit tiers. The package boundaries are verified by ArchUnit tests.

```text
HTTP client (no credentials)
        │
        ▼
┌──────────────────────────────────────────────────────────┐
│ 1. Presentation tier                                    │
│ presentation/controller                                 │
│ presentation/exception                                  │
│                                                          │
│ Accepts public HTTP requests, validates payloads, calls  │
│ business interfaces, and translates outcomes to HTTP.    │
└───────────────────────────┬──────────────────────────────┘
                            │ business service interfaces
                            ▼
┌──────────────────────────────────────────────────────────┐
│ 2. Business tier                                        │
│ business/service and business/service/impl              │
│ business/dto and business/exception                     │
│                                                          │
│ Applies state transitions, transactions, unlock rules,   │
│ invitations, notifications, and audit behavior.          │
└───────────────────────────┬──────────────────────────────┘
                            │ repository interfaces
                            ▼
┌──────────────────────────────────────────────────────────┐
│ 3. Data-access tier                                     │
│ data/repository and data/entity                         │
│                                                          │
│ Maps the domain to MySQL with JPA and performs queries.  │
└───────────────────────────┬──────────────────────────────┘
                            ▼
                          MySQL
```

## Dependency rules

1. Presentation controllers depend on `business.service` interfaces, never repositories or implementations.
2. Business implementations own transactions and depend on repositories in the data-access tier.
3. The data-access tier does not depend on the presentation or business tiers.
4. REST payloads use DTOs and never expose JPA entities directly.
5. `config` is the composition root for OpenAPI, scheduling, and demo data.
6. There is no authentication or authorization tier, filter, security configuration, token, credential, or password model.

## Public API model

Every endpoint is public. User records are ordinary profiles used only for:

- capsule ownership;
- content attribution;
- membership and approvals;
- notification recipients;
- audit attribution.

They are not accounts and contain no password or credential. Operations that need attribution take an explicit `ownerId`, `createdByUserId`, or `userId` in the request.

## Automated enforcement

`ThreeTierArchitectureTest` verifies that:

- presentation cannot access data directly;
- data cannot depend on business or presentation;
- controllers cannot depend on concrete service implementations.
