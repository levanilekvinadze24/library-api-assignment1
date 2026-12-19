# Library Management API (secure REST web service)

Spring Boot project: a backend for a library with **Authors, Books, Categories and Reviews**.
It started as the midterm project (layered architecture, Spring Data JPA, validation, file upload,
pagination) and is extended here into a **secure, documented RESTful web service** with
**Spring Security**, **centralized exception handling** and **Swagger (OpenAPI)**.

## Background

- **Midterm:** library backend (Authors, Books, Categories, Reviews) with layered architecture, Spring Data JPA, validation, cover image upload and pagination. Repo: https://github.com/levanilekvinadze24/library-api_MIdterm_
- **Assignment 1 (this repo):** the same API as a secure REST service: Spring Security (HTTP Basic, BCrypt, users in the database), JSON error handling and Swagger UI.

**Stack:** Java 21+ · Spring Boot 3.5 · Spring Web (JSON) · Spring Security (HTTP Basic, BCrypt) · Spring Data JPA (Hibernate) · PostgreSQL (H2 for quick runs/tests) · Bean Validation · springdoc-openapi (Swagger UI) · Maven

---

## Database

| | PostgreSQL (default) | H2 (profile `h2`) |
|---|---|---|
| When to use | Main database | Quick run without installing anything; used by the tests |
| Connection | `jdbc:postgresql://localhost:5432/library_db` | `jdbc:h2:mem:library_db` (in memory) |
| User / password | `postgres` / `postgres` (change with `DB_USERNAME`, `DB_PASSWORD`, `DB_URL`) | `sa` / empty |
| Tables | created automatically by Hibernate (`ddl-auto: update`) | created on start, removed on stop |
| Demo data | inserted on first start (only if tables are empty) | inserted on every start |

Tables: `authors`, `books`, `categories`, `book_categories`, `reviews`, `app_users`.

---

## 1. How to run

### Option A — H2 (no database installation needed)

```bash
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2      # Windows (or double-click run-app.cmd)
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2        # macOS / Linux
```
In IntelliJ IDEA: *Run → Edit Configurations → LibraryApiApplication* → **Environment variables**:
`SPRING_PROFILES_ACTIVE=h2` (or VM options `-Dspring.profiles.active=h2`).

### Option B — PostgreSQL

1. Create the database `library_db` (pgAdmin → *Create → Database*) **or** run `docker compose up -d`.
2. If your password is not `postgres`, set `DB_PASSWORD` (and `DB_USERNAME` / `DB_URL` if needed).
3. `mvnw.cmd spring-boot:run`

### Open

| What | URL |
|---|---|
| **Swagger UI** (try every endpoint, incl. protected ones) | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 console (profile `h2`) | http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:library_db`, user `sa` |

### Tests

```bash
mvnw.cmd test
```

---

## 2. Security

### Demo account (password stored as a BCrypt hash)

| Username | Password |
|---|---|
| `user` | `user123` |

### Access rules (`config/SecurityConfig.java`)

| Request | Who |
|---|---|
| Swagger UI, `/v3/api-docs`, `/uploads/**`, H2 console | everyone |
| `GET /api/**` (reading the catalogue) | everyone |
| `/api/profile` | authenticated |
| `POST` / `PUT` / `DELETE` on `/api/**` | authenticated |

### How it works

- **`SecurityConfig`**: `csrf.disable()`, `httpBasic(Customizer.withDefaults())`, `logout(Customizer.withDefaults())`, `SessionCreationPolicy.STATELESS`.
- **`AppUserDetailsService`**: implements `UserDetailsService`, loads the user from `app_users`.
- **`BCryptPasswordEncoder`**: hashes passwords in the database; used when checking login.
- **`JsonAuthenticationEntryPoint`**: returns **401** as JSON when credentials are missing.

### Using it

- **Swagger UI:** click **Authorize**, enter `user` / `user123`, then **Try it out**.
- **curl:** `curl -u user:user123 -X DELETE http://localhost:8080/api/reviews/1`

---

## 3. Centralized exception handling

`exception/GlobalExceptionHandler` (`@RestControllerAdvice`) turns exceptions into JSON:

```json
{
  "timestamp": "2026-12-15T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Book not found with id: 99",
  "path": "/api/books/99"
}
```

| Status | When |
|---|---|
| 400 | validation errors (`@Valid`), bad parameters, malformed JSON |
| 401 | missing or wrong credentials |
| 404 | non-existent id / endpoint |
| 409 | duplicates and business rules |
| 500 | unexpected error |

---

## 4. Requirement checklist (this assignment)

| Requirement | Where |
|---|---|
| **`@RestController`, JSON only** | `AuthorController`, `BookController`, `CategoryController`, `ReviewController`, `ProfileController` (`produces = application/json`) |
| **CRUD: GET, POST, PUT, DELETE** | authors, books, categories, reviews |
| **`SecurityConfig`** | `config/SecurityConfig.java` |
| **Protected endpoints, public Swagger** | `/api/profile` and POST/PUT/DELETE require login; Swagger UI and GET are public |
| **HTTP Basic** | `httpBasic(Customizer.withDefaults())` |
| **Logout** | `logout(Customizer.withDefaults())` |
| **CSRF disabled** | `csrf(csrf -> csrf.disable())` |
| **`UserDetailsService` + DB** | `AppUserDetailsService` + `AppUser` + `AppUserRepository` |
| **`BCryptPasswordEncoder`** | bean in `SecurityConfig` |
| **`@RestControllerAdvice`** | `GlobalExceptionHandler` |
| **Swagger / OpenAPI** | springdoc + `OpenApiConfig` (Authorize / basicAuth) + `@Operation` |

---

## 5. REST endpoints

### Profile
| Method | Path | Access |
|---|---|---|
| GET | `/api/profile` | authenticated |

### Authors / Books / Categories / Reviews
Same midterm CRUD API under `/api/authors`, `/api/books`, `/api/categories`, `/api/reviews`.
GET is public; POST, PUT and DELETE require authentication.

---

## 6. Project structure

```
src/main/java/ge/kiu/library
├── LibraryApiApplication.java
├── config/       SecurityConfig, OpenApiConfig, WebConfig, DataInitializer,
│                 JsonAuthenticationEntryPoint
├── controller/   AuthorController, BookController, CategoryController,
│                 ReviewController, ProfileController
├── dto/
├── entity/       Author, Book, Category, Review, AppUser, Role
├── exception/    custom exceptions + GlobalExceptionHandler
├── repository/
└── service/      AuthorService, BookService, CategoryService, ReviewService,
                  UserService, AppUserDetailsService, FileStorageService, CoverArtService
```
