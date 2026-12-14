# Digital Time Capsule API — Three Tier, No Authentication

A complete Java REST API for collaborative digital time capsules, organized into **presentation**, **business**, and **data-access** tiers. All endpoints are intentionally public for local development and learning. There are no login/register endpoints, JWTs, passwords, authorization headers, security filters, or authentication-related environment variables.

> This no-auth design is suitable for local development and demonstrations. Do not expose it directly to an untrusted network.

## Stack

- Java 21 and Spring Boot 3.3
- Spring Web, Bean Validation, Data JPA, and Actuator
- MySQL 8.4
- Swagger/OpenAPI
- Maven, JUnit 5, MockMvc, H2, and ArchUnit
- Docker multi-stage build and Docker Compose
- Lombok

## Three-tier structure

```text
src/main/java/com/kapil/timecapsule/
├── presentation/                 # Tier 1: REST controllers and API errors
├── business/                     # Tier 2: DTOs, rules, interfaces, implementations
├── data/                         # Tier 3: JPA entities and repositories
├── config/                       # OpenAPI and demo-data composition
└── TimeCapsuleApplication.java
```

```text
Presentation → Business interfaces/implementations → Data access → MySQL
```

Controllers inject service interfaces. They do not import repositories, entities, or service implementations. `ThreeTierArchitectureTest` enforces the dependency rules. See `ARCHITECTURE.md` for details.

## Features and endpoints

### User profiles — `/api/users`

Profiles are ordinary domain records, not accounts. They contain no credentials.

- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `PATCH /api/users/{id}/active?active=false`
- `DELETE /api/users/{id}`

### Capsules — `/api/capsules`

- Create, list, get, update, and delete
- Lock a draft
- Reopen a locked capsule as draft
- Archive an unlocked capsule
- View its audit history

### Content — `/api/capsules/{capsuleId}/contents`

- Add, list, get, update, and delete
- Hide and restore content
- Types: `MESSAGE`, `PREDICTION`, `MEMORY`, `LINK`, and `NOTE`

### Members and invitations

- Invite and list members
- Find pending invitations by email
- Accept or reject an invitation
- Change a member role
- Remove a member or leave a capsule

### Unlock rules — `/api/capsules/{capsuleId}/rules`

- Create, list, get, update, and delete
- Approve an approval rule using an explicit `userId`
- Satisfy a manual rule
- Evaluate all rules
- Rules: `DATE`, `MEMBER_APPROVAL`, `CONTENT_COUNT`, and `MANUAL`

All rules use **AND** semantics. The scheduled evaluator checks locked capsules every 60 seconds.

### Notifications — `/api/users/{userId}/notifications`

- List all or unread notifications
- Get a summary
- Mark one or all as read
- Delete one or clear all read notifications

## Business rules

- Only a `DRAFT` capsule can be edited.
- A capsule requires at least one unlock rule before it can be locked.
- Content cannot be read while the capsule is `LOCKED`.
- An `UNLOCKED` capsule can be archived.
- Capsule optimistic locking prevents silent concurrent updates.
- The owner profile, creator profile, approval profile, and notification recipient are supplied using explicit IDs; these IDs provide attribution only and do not grant or verify access.

# Run on macOS with Docker

## 1. Install Docker Desktop

Install [Docker Desktop for Mac](https://www.docker.com/products/docker-desktop/), start it, and wait until the engine is running.

Verify in Terminal:

```bash
docker --version
docker compose version
```

The images support both Apple Silicon and Intel Macs. You do not need to install Java, Maven, or MySQL for the Docker workflow.

## 2. Extract and enter the project

```bash
unzip digital-time-capsule-api-3tier-noauth.zip
cd digital-time-capsule-api-3tier-noauth
```

## 3. Start API and MySQL

No authentication setup or token secret is needed. The committed defaults are sufficient for local use:

```bash
docker compose up --build -d
```

The first run downloads the Java build image, dependencies, runtime image, and MySQL image. It can take a few minutes.

Check status:

```bash
docker compose ps
```

Follow API logs:

```bash
docker compose logs -f api
```

Wait until both `mysql` and `api` report `healthy`. Press `Ctrl+C` to stop following logs; the containers remain running.

## 4. Open the application

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>
- Health: <http://localhost:8080/actuator/health>
- MySQL from macOS: `localhost:3306`

Swagger has no Authorize button because no security scheme is configured.

## 5. Use the seeded data

Demo data is enabled by default. List the two seeded user profiles:

```bash
curl -s http://localhost:8080/api/users | python3 -m json.tool
```

List seeded capsules:

```bash
curl -s http://localhost:8080/api/capsules | python3 -m json.tool
```

The seeded profiles are:

- `demo@example.com`
- `friend@example.com`

They have no passwords and require no login.

## 6. Complete API example

Create a user profile:

```bash
USER_ID=$(curl -s -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Kapil","email":"kapil@example.com"}' \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')

echo "$USER_ID"
```

Create a capsule using that profile as owner:

```bash
CAPSULE_ID=$(curl -s -X POST http://localhost:8080/api/capsules \
  -H 'Content-Type: application/json' \
  -d "{\"title\":\"Open in the future\",\"description\":\"My developer predictions\",\"ownerId\":$USER_ID}" \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])')

echo "$CAPSULE_ID"
```

Add content:

```bash
curl -s -X POST "http://localhost:8080/api/capsules/$CAPSULE_ID/contents" \
  -H 'Content-Type: application/json' \
  -d "{\"type\":\"PREDICTION\",\"title\":\"AI in 2028\",\"body\":\"Agents will handle repetitive work.\",\"createdByUserId\":$USER_ID}" \
  | python3 -m json.tool
```

Add a content-count unlock rule:

```bash
curl -s -X POST "http://localhost:8080/api/capsules/$CAPSULE_ID/rules" \
  -H 'Content-Type: application/json' \
  -d '{"ruleType":"CONTENT_COUNT","requiredContentCount":1}' \
  | python3 -m json.tool
```

Lock and evaluate the capsule:

```bash
curl -s -X POST "http://localhost:8080/api/capsules/$CAPSULE_ID/lock" \
  | python3 -m json.tool

curl -s -X POST "http://localhost:8080/api/capsules/$CAPSULE_ID/rules/evaluate" \
  | python3 -m json.tool
```

Because the capsule has one visible content item, the rule is satisfied and evaluation unlocks it.

No command uses a token, cookie, login, password, or `Authorization` header.

## Optional local configuration

The application starts without an `.env` file. To customize ports or database credentials:

```bash
cp .env.example .env
```

Available values:

```dotenv
MYSQL_DATABASE=time_capsule
MYSQL_USER=timecapsule
MYSQL_PASSWORD=timecapsule
MYSQL_ROOT_PASSWORD=root_local_only
MYSQL_PORT=3306
API_PORT=8080
SEED_DEMO_DATA=true
```

These passwords protect the MySQL service only; they are not API user credentials.

## Stop, restart, or reset

Stop while preserving MySQL data:

```bash
docker compose down
```

Restart without rebuilding:

```bash
docker compose up -d
```

Delete containers and all MySQL data:

```bash
docker compose down -v --remove-orphans
```

Start clean:

```bash
docker compose up --build -d
```

If you previously ran an authenticated version of this project, use the reset command so MySQL creates the new password-free user-profile schema from a fresh volume.

## Run tests in Docker

The multi-stage Docker build runs Maven tests before creating the runtime image:

```bash
docker build --target build -t digital-time-capsule-api-noauth-test .
```

Or:

```bash
make test
```

The tests cover public endpoint access, capsule workflow behavior, and three-tier dependency boundaries.

## Run outside Docker (optional)

Install Java 21 and Maven 3.9. Start only MySQL:

```bash
docker compose up -d mysql
export DB_URL='jdbc:mysql://localhost:3306/time_capsule?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
export DB_USERNAME=timecapsule
export DB_PASSWORD=timecapsule
mvn spring-boot:run
```

Run tests with H2:

```bash
mvn test
```

## Useful commands

```bash
make up       # build and start API + MySQL
make logs     # follow API logs
make ps       # show status
make down     # stop and preserve database
make reset    # stop and delete database volume
```

Connect to MySQL inside its container:

```bash
docker compose exec mysql mysql -utimecapsule -ptimecapsule time_capsule
```

## macOS troubleshooting

### Port 8080 is in use

Create `.env` and set:

```dotenv
API_PORT=8081
```

Then open `http://localhost:8081`.

### Port 3306 is in use

Set:

```dotenv
MYSQL_PORT=3307
```

The API still reaches MySQL internally on port 3306.

### Containers are unhealthy

```bash
docker compose ps
docker compose logs --tail=200 mysql
docker compose logs --tail=200 api
curl -i http://localhost:8080/actuator/health
```

### Old schema or database settings remain

MySQL volumes persist after `docker compose down`. Reset them:

```bash
docker compose down -v --remove-orphans
docker compose up --build -d
```

## Production warning

This variant deliberately has no access control. Before any shared or production deployment, add an appropriate identity and authorization design, database migrations, TLS, secret management, CORS restrictions, rate limiting, monitoring, and audit retention. Do not treat a supplied `userId` as verified identity.
