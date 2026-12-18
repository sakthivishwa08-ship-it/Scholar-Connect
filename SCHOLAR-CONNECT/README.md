# Scholar Connect

Scholar Connect is a multilingual Scholarship Discovery and Management Platform with live external scholarship discovery, official provider links, personalized recommendations, and automated email notifications.

## Technology Stack

- **Frontend**: React 19, Vite 8, React Router 7, Axios, i18next, react-i18next, Lucide React, Recharts
- **Backend**: Java 17, Spring Boot 3.4.1, Spring Data JPA / Hibernate (`ddl-auto=validate`), Spring Security (JWT), Spring Boot Mail, Thymeleaf, Jsoup
- **Database**: MySQL (`utf8mb4_unicode_ci`)
- **Database Migrations**: Flyway (`backend/src/main/resources/db/migration`)

## Project Structure

- `frontend/` - React + Vite multilingual UI (`en`, `ta`, `hi`, `te`, `ml`, `kn`)
- `backend/` - Spring Boot REST API, discovery scheduler, recommendation engine, and email notification service
- `database/` - Schema documentation and references (`migrations/` are managed via Flyway in `backend/src/main/resources/db/migration`)
- `api-contracts/` - OpenAPI specification

## Prerequisites

- Java 17+
- Apache Maven 3.9+
- Node.js 18+ and npm
- MySQL 8.0+ (running on `localhost:3306`)

## Environment Variables

Copy `backend/.env.example` and configure your local environment variables (never commit real secrets):

```properties
DB_URL=jdbc:mysql://localhost:3306/scholar_connect?useUnicode=true&characterEncoding=utf8&createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=scholarconnect
DB_PASSWORD=your-db-password

JWT_SECRET=your-64-byte-random-secret-key
JWT_EXPIRATION_MS=86400000

APP_FRONTEND_URL=http://localhost:5173
APP_CORS_ORIGINS=http://localhost:5173

MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-smtp-email@example.com
MAIL_PASSWORD=your-smtp-app-password
MAIL_FROM=no-reply@scholarconnect.local
MAIL_ENABLED=false

DISCOVERY_ENABLED=true
DISCOVERY_USER_AGENT=ScholarConnectBot/1.0
DISCOVERY_RATE_LIMIT_MS=1500
```

For the frontend, copy `frontend/.env.example` to `frontend/.env`:

```properties
VITE_API_BASE_URL=http://localhost:8080/api
```

## Database & Flyway Migrations

1. Ensure MySQL is running and `DB_USERNAME` / `DB_PASSWORD` have permissions on `scholar_connect`.
2. Back up any existing `scholar_connect` data before running migrations:
   ```powershell
   mysqldump -u <DB_USERNAME> -p scholar_connect > backup_scholar_connect.sql
   ```
3. Flyway migrations (`V1__core_schema.sql` through `V5__seed_initial_data.sql`) run automatically on Spring Boot startup (`spring.jpa.hibernate.ddl-auto=validate`).

## Running the Backend

```powershell
cd SCHOLAR-CONNECT/backend
mvn spring-boot:run
```

Default seeded demo credentials (created only if missing by `DataInitializer`):
- Student: `student@example.com` / `Student@1234`
- Admin: `admin@scholarconnect.demo` / `Admin@1234`

## Running the Frontend

```powershell
cd SCHOLAR-CONNECT/frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Testing

### Backend Unit & Integration Tests
```powershell
cd SCHOLAR-CONNECT/backend
mvn test
```

### Frontend Lint & Build
```powershell
cd SCHOLAR-CONNECT/frontend
npm run lint
npm run build
```

## Key Features Implemented

1. **Official Scholarship Website Links**: Validated HTTP/HTTPS URLs distinguishing official `.gov.in` / `.ac.in` / `.edu` portals from private and third-party sources, opening in new tabs (`target="_blank" rel="noopener noreferrer"`).
2. **Complete Multilingual Support**: Full static UI and database `scholarship_translations` support for English (`en`), Tamil (`ta`), Hindi (`hi`), Telugu (`te`), Malayalam (`ml`), and Kannada (`kn`) with Noto Sans Indic fonts and automatic English fallback.
3. **Live Discovery & Recommendations**: Robots.txt-aware and rate-limited external portal/RSS parser, duplicate prevention via `content_hash`, date-verified live statuses (`UPCOMING`, `CURRENTLY_OPEN`, `CLOSING_SOON`, `CLOSED`, `EXPIRED`, `VERIFICATION_REQUIRED`), admin verification queue, and preliminary profile matching.
4. **Email Notification System**: Localized Thymeleaf HTML emails, configurable SMTP via environment variables, per-user notification preferences, email verification, deduplication keys, and automated 7/3/1-day deadline reminders.
