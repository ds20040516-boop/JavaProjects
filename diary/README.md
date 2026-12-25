# Advocate Case Diary

A full-stack Spring Boot and SQL Server web application for managing an advocate's daily cause list, clients, courts, legal sections, hearing history, client documents, and Hindi/English court application drafts.

## Tech Stack

- **Language & Runtime:** Java 27
- **Framework:** Spring Boot 4.2.1 (Spring Web MVC, Spring Data JPA, Spring Security, Jakarta Validation)
- **ORM & Database:** Hibernate 7.4.18, Microsoft SQL Server (`mssql-jdbc`), Unicode `NVARCHAR` support via `hibernate.use_nationalized_character_data=true`
- **Frontend:** Vanilla HTML, CSS, and JavaScript served directly from `src/main/resources/static/` (`index.html`, `case.html`, `style.css`, `api.js`)
- **Build Tool:** Maven

## Key Features

- **Daily Cause List & Case Tracking:** View today's and tomorrow's active hearings, filter cases by status (`ACTIVE`, `CLOSED`, `DISPOSED`), search by case number, client name, or opposite party, and record hearing updates and case disposals.
- **Relational Data Model:** Links `LegalCase` to `Client` (`@ManyToOne`), `Court` (`@ManyToOne`), `HearingHistory` (`@OneToMany` with cascade and orphan removal), and `LegalSection` (`@ManyToMany` via `case_sections`), with composite unique constraints (`uk_legal_case_case_number_court`, `uk_court_name_category_location`, `uk_legal_section_act_number`).
- **Query Optimization:** Uses `JOIN FETCH` and `LEFT JOIN FETCH` in `LegalCaseRepository` to load case summaries and full details without N+1 queries while sorting `NULL` hearing dates last.
- **Secure Client Document Management:** Supports uploading, listing, downloading, and deleting client documents (`AADHAAR`, `PAN`, `PHOTO`, `VAKALATNAMA`, `FIR_COPY`, `ORDER_COPY`, `OTHER`) with UUID filenames, path-traversal guards, `%PDF`/JPEG/PNG magic-byte signature validation, safe `ClientDocumentResponse` DTOs (hiding `storedFilePath`), and `TransactionSynchronization.afterCommit()` disk cleanup.
- **Bilingual Court Application Drafting:** Generates structured Hindi (`hi`, default) and English (`en`) drafts for `CLIENT_EXEMPTION`, `ADJOURNMENT`, and court-level `ADVOCATE_LEAVE` applications.
- **Security & Validation:** Form login, HTTP Basic, 30-day remember-me authentication, BCrypt password hashing, cookie-based CSRF tokens (`CookieCsrfTokenRepository.withHttpOnlyFalse()` sent via `X-XSRF-TOKEN`), cross-field `@AssertTrue` validators, and centralized exception handling in `GlobalExceptionHandler`.

## Project Structure

```text
src/main/
├── java/com/advocate/diary/
│   ├── DiaryApplication.java
│   ├── config/
│   │   └── SecurityConfig.java
│   ├── controller/
│   │   ├── ApplicationController.java
│   │   ├── ClientController.java
│   │   ├── ClientDocumentController.java
│   │   ├── CourtController.java
│   │   ├── LegalCaseController.java
│   │   └── LegalSectionController.java
│   ├── dto/
│   │   ├── requestdto/
│   │   └── responsedto/
│   ├── entity/
│   ├── exception/
│   │   ├── DuplicateResourceException.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── ResourceNotFoundException.java
│   ├── repository/
│   └── service/
└── resources/
    ├── application.properties
    └── static/
        ├── api.js
        ├── case.html
        ├── index.html
        └── style.css
```

## Configuration

Set sensitive values via environment variables or a gitignored `src/main/resources/application-local.properties` file rather than committing credentials to Git:

| Property | Purpose | Example / Default |
| --- | --- | --- |
| `spring.datasource.url` | SQL Server JDBC URL | `jdbc:sqlserver://localhost:1433;databaseName=Advocate_Digital_Diary;encrypt=true;trustServerCertificate=true;` |
| `spring.datasource.username` | SQL Server login | `advocatedigitaldiary` |
| `spring.datasource.password` | SQL Server password | Set via `DB_PASSWORD` or `application-local.properties` |
| `spring.jpa.hibernate.ddl-auto` | Schema management | `update` |
| `spring.jpa.open-in-view` | Disable OSIV session leak | `false` |
| `spring.jpa.properties.hibernate.use_nationalized_character_data` | Store Devanagari/Unicode in `NVARCHAR` | `true` |
| `app.upload.dir` | Root folder for uploaded client files | `C:/AdvocateDiary/uploads` |
| `spring.servlet.multipart.max-file-size` | Single file upload limit | `10MB` |
| `spring.servlet.multipart.max-request-size` | Multipart request limit | `10MB` |
| `app.advocate.name` | Advocate name on generated drafts | `Advocate Name` |
| `app.advocate.enrollment-no` | Bar enrollment number on drafts | `21` |
| `app.advocate.chamber-address` | Chamber/court address on drafts | `Amroha District Court` |
| `app.security.username` | Application login username | Set via `APP_SECURITY_USERNAME` |
| `app.security.password-hash` | BCrypt hash of login password | Set via `APP_SECURITY_PASSWORD_HASH` |
| `app.security.remember-me-key` | Secret key for remember-me cookies | Set via `APP_REMEMBER_ME_KEY` |

## Local Setup & Run

1. Create the `Advocate_Digital_Diary` database in Microsoft SQL Server (Mixed Mode authentication enabled, TCP/IP enabled on port `1433` if using a named instance such as `SQLEXPRESS`).
2. Provide your database password, BCrypt password hash, and remember-me key using environment variables or `application-local.properties` (`local` profile).
3. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

4. Open `http://localhost:8080` in a browser and sign in with your configured credentials.

## REST API Endpoints

All endpoints under `/diary/**` require authentication. State-changing requests (`POST`, `PUT`, `DELETE`) include the `X-XSRF-TOKEN` header matching the `XSRF-TOKEN` cookie.

### Cases (`/diary/cases`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/diary/cases` | Register a new legal case (validates `paidFee <= totalFee` and case uniqueness per court) |
| `GET` | `/diary/cases` | List `ACTIVE` cases scheduled for today and tomorrow |
| `GET` | `/diary/cases/status/{status}` | List cases by status (`ACTIVE`, `CLOSED`, `DISPOSED`) |
| `GET` | `/diary/cases/{id}` | Fetch full case details, fees, hearings, and attached legal sections |
| `GET` | `/diary/cases/search?keyword=` | Search cases by case number, client name, or opposite party |
| `PUT` | `/diary/cases/{id}/hearing` | Record a hearing note and update `nextHearingDate` (active cases only) |
| `PUT` | `/diary/cases/{id}/close` | Mark an active case as `CLOSED` with disposal date and remark |

### Clients (`/diary/clients`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/diary/clients` | Create a new client |
| `GET` | `/diary/clients` | List all clients sorted by name |
| `GET` | `/diary/clients/{id}` | Fetch a single client by ID |
| `GET` | `/diary/clients/search/keyword?keyword=` | Search clients by name or phone |
| `PUT` | `/diary/clients` | Update an existing client |
| `DELETE` | `/diary/clients/{id}` | Delete a client and clean up stored document files after commit |

### Client Documents (`/diary/clients/{clientId}/documents`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/diary/clients/{clientId}/documents` | Upload a JPEG, PNG, or PDF (`multipart/form-data` with `documentType` and `file`) |
| `GET` | `/diary/clients/{clientId}/documents` | List uploaded document metadata (`ClientDocumentResponse`) |
| `GET` | `/diary/clients/{clientId}/documents/{docId}/download` | Stream a stored document with `X-Content-Type-Options: nosniff` |
| `DELETE` | `/diary/clients/{clientId}/documents/{docId}` | Delete document metadata and remove the file on disk after commit |

### Courts (`/diary/courts`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/diary/courts` | Create a court |
| `GET` | `/diary/courts` | List all courts sorted by name |
| `GET` | `/diary/courts/{id}` | Fetch a court by ID |
| `GET` | `/diary/courts/category/{category}` | Filter courts by `CourtCategory` |
| `PUT` | `/diary/courts` | Update a court |
| `DELETE` | `/diary/courts/{id}` | Delete a court |

### Legal Sections (`/diary/sections`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/diary/sections` | Create an act/section entry |
| `GET` | `/diary/sections` | List or filter sections by optional `sectionNumber` and `actName` |
| `GET` | `/diary/sections/{id}` | Fetch a section by ID |
| `PUT` | `/diary/sections` | Update a section |
| `DELETE` | `/diary/sections/{id}` | Delete a section |

### Application Drafts (`/diary`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/diary/cases/{caseId}/applications` | Generate a Hindi (`hi`) or English (`en`) `CLIENT_EXEMPTION` or `ADJOURNMENT` draft |
| `POST` | `/diary/courts/{courtId}/leave-note` | Generate a Hindi (`hi`) or English (`en`) `ADVOCATE_LEAVE` note for a court |
