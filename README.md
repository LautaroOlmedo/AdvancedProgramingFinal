# Anime REST API

**A small REST API that catalogs animes from Dragon Ball, Dragon Ball Z, Naruto and One Piece.**

**Version:** 1.0.0

# Prerequisites
* JDK 25
* Gradle (the wrapper `./gradlew` is included)

**Technology Stack:** Java 25, Spring Boot 4.0.6, Spring Security 6, Spring Web MVC, Bean Validation (Jakarta), jjwt 0.12.6, JUnit 5.

**Run the application**

1. Default run with the bundled in-memory store:

   ```
   ./gradlew bootRun
   ```

   The service binds to `http://localhost:8080`. On the first start the user store is empty, so an admin user is auto-seeded with the credentials configured in `application.properties` (default `admin` / `change-me`).

2. Override the secrets via environment variables:

   ```
   JWT_SECRET="a-very-long-random-secret-of-at-least-32-bytes" \
   ADMIN_USERNAME=admin \
   ADMIN_PASSWORD="change-me" \
   ./gradlew bootRun
   ```

Done, the service is ready.

**How to test?**

```
./gradlew test
```

All available tests (domain unit tests + Spring Security integration test) start automatically.

# Architecture

This service follows a Hexagonal Architecture (Ports & Adapters) so the core domain stays independent of Spring, the web layer, and the persistence mechanism.

**Domain Layer** (`domain/`): pure Java entities (`Anime`, `User`) and the exceptions they raise. Has no Spring or framework imports.

**Application Layer** (`application/`):
* `port.in` — driving ports (use case interfaces): `CreateAnimeUseCase`, `UpdateAnimeUseCase`, `DeleteAnimeUseCase`, `GetAnimeUseCase`, `RegisterUserUseCase`, `LoginUseCase`, `RefreshTokenUseCase`.
* `port.out` — driven ports: `AnimeRepository`, `UserRepository`, `PasswordHasher`, `TokenProvider`.
* `service` — `AnimeService` and `AuthService` implement the use cases and depend only on driven ports.

**Infrastructure Layer** (`infrastructure/`): all the adapters.
* `adapter/in/web` — `AnimeController`, `AuthController`, DTOs, mapper, `GlobalExceptionHandler`.
* `adapter/out/persistence` — `InMemoryAnimeRepository`, `InMemoryUserRepository` (`ConcurrentHashMap` based).
* `security` — `JwtTokenProvider`, `BcryptPasswordHasher`, `JwtAuthenticationFilter`, `SecurityConfig`, REST entry point and access denied handler.
* `config` — `UseCaseConfig` (wires services from ports), `AdminBootstrap` (seeds the admin user), and `AnimeBootstrap` (seeds Dragon Ball, Dragon Ball Z and Naruto).

1. **Business Logic**

   The service exposes a CRUD over `Anime` entities and a stateless authentication flow built on JWT (access + refresh tokens). Soft deletes set `active = false` instead of removing the record. Reads only return active animes.

2. **Requirements**
   * Anime CRUD: any authenticated user can read and update; only `ADMIN` can create or delete.
   * Authentication: `POST /api/auth/register` and `POST /api/auth/login` are public. Every other endpoint requires a valid `Authorization: Bearer <accessToken>` header.
   * Refresh: `POST /api/auth/refresh` exchanges a refresh token for a new pair. The old refresh token is invalidated on use (rotation via in-memory `jti` whitelist).

   2.1 *Functional Requirements*
   * Register and log in users (passwords hashed with BCrypt).
   * Issue access + refresh JWTs signed with HS256.
   * CRUD anime records with role-based authorization.
   * Soft delete only — `DELETE` flips the `active` flag.

   2.2 *Non-Functional Requirements*
   * Stateless: no HTTP session is created, all auth state lives in the JWT.
   * Domain layer is framework-agnostic, can be lifted out of Spring without changes.

3. **Data Model**

   *Anime*

   | Field            | Type         | Notes                              |
   |------------------|--------------|------------------------------------|
   | id               | UUID         | server-assigned                    |
   | name             | String       | required, 1–100 chars              |
   | series           | AnimeSeries  | `DRAGON_BALL`, `DRAGON_BALL_Z`, `NARUTO`, `ONE_PIECE` |
   | episodeCount     | int          | ≥ 0                                |
   | characterCount   | int          | ≥ 0                                |
   | createdAt        | Instant      | server-assigned at create          |
   | active           | boolean      | true on create, false after delete |

   *User*

   | Field        | Type    | Notes                            |
   |--------------|---------|----------------------------------|
   | id           | UUID    | server-assigned                  |
   | username     | String  | unique, 3–50 chars               |
   | passwordHash | String  | BCrypt                           |
   | role         | Role    | `USER` or `ADMIN`                |
   | active       | boolean | always true in this iteration    |

4. **API Endpoint Design**

   All endpoints below are JSON over HTTP. Errors are returned as
   `{ "timestamp", "status", "error", "message", "path" }`.

   Only the endpoints listed below are valid. Any other path returns:
   * `401 Unauthorized` if the caller is anonymous (the security filter rejects the request before routing — this avoids letting unauthenticated clients enumerate URLs).
   * `404 Not Found` with a JSON body of the form `{ "status": 404, "error": "Not Found", "message": "No endpoint GET /api/foo", … }` once the caller is authenticated.

   The same applies to wrong HTTP methods on a known path and to typos in the path segments.

   *POST /api/auth/register* (public)

   Request:
   ```
   { "username": "alice", "password": "password1" }
   ```
   Success: `201 Created`
   ```
   { "id": "…", "username": "alice", "role": "USER" }
   ```
   Errors: `400 Bad Request`, `409 Conflict`.

   *POST /api/auth/login* (public)

   Request:
   ```
   { "username": "alice", "password": "password1" }
   ```
   Success: `200 OK`
   ```
   { "accessToken": "…", "refreshToken": "…", "expiresIn": 900, "tokenType": "Bearer" }
   ```
   Errors: `400 Bad Request`, `401 Unauthorized`.

   *POST /api/auth/refresh* (public)

   Request:
   ```
   { "refreshToken": "…" }
   ```
   Success: `200 OK` (rotated tokens, same shape as `/login`).
   Errors: `401 Unauthorized` if the token is invalid, expired, or already consumed.

   *GET /api/animes* (any authenticated user)

   Query params: `series` (optional, one of the enum values).
   Success: `200 OK`
   ```
   [
     {
       "id": "…",
       "name": "Naruto",
       "series": "NARUTO",
       "episodeCount": 220,
       "characterCount": 100,
       "createdAt": "2026-05-03T10:00:00Z",
       "active": true
     }
   ]
   ```

   *GET /api/animes/{id}* (any authenticated user)

   Success: `200 OK` with the same shape as the list element.
   Errors: `404 Not Found` if missing or already soft-deleted.

   *POST /api/animes* (ADMIN only)

   Request:
   ```
   { "name": "One Piece", "series": "ONE_PIECE", "episodeCount": 1100, "characterCount": 500 }
   ```
   Success: `201 Created` with `Location` header and the persisted entity in the body.
   Errors: `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`.

   *PUT /api/animes/{id}* (any authenticated user)

   Request body identical to `POST`. Updates `name`, `series`, `episodeCount`, `characterCount`. `id`, `createdAt` and `active` are immutable through this endpoint.
   Success: `200 OK` with the updated entity.
   Errors: `400 Bad Request`, `401 Unauthorized`, `404 Not Found`.

   *DELETE /api/animes/{id}* (ADMIN only)

   Soft delete — flips `active` to `false`.
   Success: `204 No Content`.
   Errors: `401 Unauthorized`, `403 Forbidden`, `404 Not Found`.

5. **Walkthrough with curl**

   ```bash
   # Register a normal user
   curl -X POST http://localhost:8080/api/auth/register \
        -H 'Content-Type: application/json' \
        -d '{"username":"alice","password":"password1"}'

   # Log in as the seeded admin
   ADMIN=$(curl -s -X POST http://localhost:8080/api/auth/login \
        -H 'Content-Type: application/json' \
        -d '{"username":"admin","password":"change-me"}')
   ACCESS=$(echo "$ADMIN" | jq -r .accessToken)

   # Create an anime as admin
   curl -X POST http://localhost:8080/api/animes \
        -H "Authorization: Bearer $ACCESS" \
        -H 'Content-Type: application/json' \
        -d '{"name":"Naruto","series":"NARUTO","episodeCount":220,"characterCount":100}'

   # Read the catalog as alice
   ALICE=$(curl -s -X POST http://localhost:8080/api/auth/login \
        -H 'Content-Type: application/json' \
        -d '{"username":"alice","password":"password1"}')
   ALICE_ACCESS=$(echo "$ALICE" | jq -r .accessToken)

   curl -H "Authorization: Bearer $ALICE_ACCESS" http://localhost:8080/api/animes
   ```

6. **Configuration**

   `src/main/resources/application.properties`:

   ```
   jwt.secret=${JWT_SECRET:change-me-change-me-change-me-change-me}
   jwt.access-token-ttl=PT15M
   jwt.refresh-token-ttl=P7D
   admin.bootstrap.username=${ADMIN_USERNAME:admin}
   admin.bootstrap.password=${ADMIN_PASSWORD:change-me}
   ```

   The JWT secret must be at least 32 bytes long (HS256 requirement).

7. **SOLID Principles**

   All five SOLID principles are observable in the codebase. The hexagonal layout is what makes most of them fall out for free.

   *S — Single Responsibility Principle*

   Each class has one reason to change.
   * `application/service/AnimeService.java` — only anime CRUD use cases.
   * `application/service/AuthService.java` — only register / login / refresh.
   * `infrastructure/security/JwtTokenProvider.java` — only JWT issuing & parsing.
   * `infrastructure/security/BcryptPasswordHasher.java` — only password hashing.
   * `infrastructure/config/AdminBootstrap.java` — only admin seeding.
   * `infrastructure/config/AnimeBootstrap.java` — only anime seeding (kept separate from the admin bootstrap on purpose).
   * `infrastructure/adapter/in/web/exception/GlobalExceptionHandler.java` — only HTTP error mapping.

   *O — Open/Closed Principle*

   The system is open for extension and closed for modification thanks to ports & adapters: adding a new persistence or token strategy is a pure addition.
   * `application/port/out/AnimeRepository.java`, `application/port/out/UserRepository.java` — adding a SQL or Mongo adapter requires zero changes in `AnimeService` / `AuthService`.
   * `application/port/out/TokenProvider.java` — could be swapped for a Paseto / opaque-token adapter without touching `AuthService`.
   * `infrastructure/adapter/out/persistence/InMemoryAnimeRepository.java` plugs into the same port; replacing it is additive.

   *L — Liskov Substitution Principle*

   Concrete adapters are fully substitutable for their port without surprising the caller.
   * `BcryptPasswordHasher` ↔ `PasswordHasher` — `AuthService` works identically with any other `PasswordHasher`.
   * `JwtTokenProvider` ↔ `TokenProvider`.
   * `InMemoryAnimeRepository` ↔ `AnimeRepository`.
   * The unit tests prove substitutability: `src/test/.../AuthServiceTest.java` swaps in a `FakeHasher` and `FakeTokenProvider` and the production logic is unchanged.

   *I — Interface Segregation Principle*

   Use cases are split into narrow interfaces so callers depend only on what they need.
   * `application/port/in/CreateAnimeUseCase.java`, `UpdateAnimeUseCase.java`, `DeleteAnimeUseCase.java`, `GetAnimeUseCase.java` — `AnimeController` injects each one separately instead of pulling in a fat `AnimeUseCase` interface.
   * `application/port/in/RegisterUserUseCase.java`, `LoginUseCase.java`, `RefreshTokenUseCase.java` — three separate ports implemented by `AuthService`; `AuthController` depends on the three independently.

   *D — Dependency Inversion Principle*

   High-level modules depend on abstractions, not concretions — this is the backbone of the hexagonal layout.
   * `application/service/AnimeService.java` depends on `AnimeRepository` (interface), not on `InMemoryAnimeRepository`.
   * `application/service/AuthService.java` depends on `UserRepository`, `PasswordHasher`, `TokenProvider` — all interfaces.
   * `infrastructure/security/JwtAuthenticationFilter.java` depends on the `TokenProvider` port, not on `JwtTokenProvider`.
   * Wiring happens in `infrastructure/config/UseCaseConfig.java`, the only place that knows both sides of each port.

8. **Next Iterations & Discussion Points**

   * Replace the in-memory repositories with a JPA / SQL adapter (the ports stay unchanged).
   * Persist the refresh-token whitelist out of process so refresh survives restarts.
   * Add account management endpoints (deactivate user, change password, promote to admin).
   * Add observability (Prometheus metrics, structured logging, request tracing).

*Author:*
Lautaro Olmedo
LinkedIn: https://www.linkedin.com/in/lautaro-olmedo-648854224/
