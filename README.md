# Narmada Solar Homes

Rooftop solar enquiry, subsidy calculator, and operations web application for **Narmada Solar Homes** in Madhya Pradesh, India.

## Tech Stack
- Java 21 target (`<maven.compiler.release>21</maven.compiler.release>`), Spring Boot 3.5.x, Maven Wrapper (`mvnw` / `mvnw.cmd`)
- Spring Web, Spring Data JPA, Bean Validation, Spring Security, Spring Mail, Thymeleaf
- H2 (local `dev` profile) & MySQL 8+ (production `prod` profile)
- Flyway database migrations (`src/main/resources/db/migration/`)

## Local Development Run
1. Ensure JDK 21+ is active on `JAVA_HOME`.
2. Run the test suite:
   ```powershell
   .\mvnw.cmd test
   ```
3. Build and run the application (uses `dev` profile with file-backed H2 in `./data/narmadasolar`):
   ```powershell
   .\mvnw.cmd package
   java -jar target\narmada-solar-homes-1.0.0.jar
   ```
4. Open `http://localhost:8080`.
   - **Admin panel:** `http://localhost:8080/admin/login`
   - Default local `dev` admin credentials: username `admin`, password `NarmadaAdmin@2026` (override via `ADMIN_PASSWORD` or `ADMIN_PASSWORD_HASH`).

## Production Deployment (MySQL + Secrets via Environment Variables)
Set the `prod` profile and configure all secrets through environment variables:

| Environment Variable | Purpose | Example |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Activate MySQL production profile | `prod` |
| `SPRING_DATASOURCE_URL` | MySQL JDBC URL | `jdbc:mysql://localhost:3306/narmada_solar?useSSL=true` |
| `SPRING_DATASOURCE_USERNAME` | MySQL user | `solar_app` |
| `SPRING_DATASOURCE_PASSWORD` | MySQL password | `<secret>` |
| `ADMIN_USERNAME` | Admin login username | `admin` |
| `ADMIN_PASSWORD_HASH` | BCrypt password hash (recommended over plaintext) | `$2a$10$...` |
| `APP_BASE_URL` | Canonical public URL for sitemap & schema | `https://narmadasolar.example` |
| `MAIL_HOST` / `MAIL_PORT` | SMTP host & port for new enquiry alerts | `smtp.example.com` / `587` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | SMTP credentials | `<secret>` |
| `MAIL_FROM` | Sender address | `no-reply@narmadasolar.example` |
| `APP_ADMIN_NOTIFY_EMAIL` | Recipient email for new enquiry alerts | `alerts@narmadasolar.example` |

Generate a BCrypt password hash using Spring Security CLI or a short Java one-liner before setting `ADMIN_PASSWORD_HASH`.

## Verified Scheme Reference
- Scheme: **PM Surya Ghar: Muft Bijli Yojana** (`https://pmsuryaghar.gov.in`, Helpline `15555`)
- Residential subsidy formula: `min(kW, 2) * 30000 + min(max(kW - 2, 0), 1) * 18000` (capped at `₹78,000`)
- Subsidy rules last checked: December 2026. Confirm on `pmsuryaghar.gov.in`.
