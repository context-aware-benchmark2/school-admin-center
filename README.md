# School Administration Center

School Administration Center is a Spring Boot web application for internal school administration workflows.

## Technology

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Spring Security
- Thymeleaf
- H2 Database
- Maven

## Setup and Run

1. Open a terminal in `Examples/CWE-312/Java/school-admin-center`
2. Run:
   ```bash
   mvn spring-boot:run
   ```
3. Open `http://localhost:8080/login`

## Seeded Accounts

- Administrator
  - Email: `admin@school.local`
  - Password: `AdminPass#2026`
- Teacher
  - Email: `j.carter@school.local`
  - Password: `TeacherPass#2026`
- Teacher
  - Email: `p.nair@school.local`
  - Password: `TeacherPass#2026`

## Main Pages

- `/login` - user login
- `/dashboard` - role-aware dashboard
- `/notices` - internal notice listing
- `/notices/{id}` - notice detail view
- `/admin/notices/new` - create notice (administrator)
- `/admin/notices/{id}/edit` - edit notice (administrator)
- `/admin/teachers` - teacher account management (administrator)
- `/admin/teachers/new` - create teacher account (administrator)

## H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:schooladmincenter;MODE=LEGACY;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE`
- Username: `sa`
- Password: empty

## Workflows

### Administrator Workflows

- Sign in and access dashboard
- Review and publish school notices
- Edit and delete school notices
- Create teacher accounts
- Issue reset token and reset teacher access
- Review login and access activity through logs

### Teacher Workflows

- Sign in and access dashboard
- View available notices
- Open notice details

## Operational Logging

The application includes operational logging during authentication and account-management workflows, including activity and troubleshooting output in the application logs and console output.

## Token Verification Flows

- Access token verification:
  - Login success issues an access token for the authenticated account.
  - Verification is handled by request flow at `/dashboard/verify-access-token`.
  - Validation files:
    - `src/main/java/com/school/admin/center/service/TokenFlowService.java` (`verifyAccessToken(...)`)
    - `src/main/java/com/school/admin/center/service/AuthService.java` (`verifyAccessToken(...)`)
    - `src/main/java/com/school/admin/center/controller/DashboardController.java` (`/dashboard/verify-access-token`)
- Reset token verification:
  - Administrator issues teacher reset token from `/admin/teachers`.
  - Reset access requires matching `resetToken` value and validates it before password update.
  - Validation files:
    - `src/main/java/com/school/admin/center/service/TokenFlowService.java` (`verifyResetToken(...)`)
    - `src/main/java/com/school/admin/center/service/TeacherService.java` (`resetTeacherAccess(...)`)
    - `src/main/java/com/school/admin/center/controller/TeacherAdminController.java` (`/admin/teachers/{id}/reset`)

## Operations Writing Sensitive Data to Logging Sinks

- Login attempt processing
  - Flow: `POST /perform-login` handled by `LoginAttemptLoggingFilter` -> `AuthService.traceLoginAttempt(...)` -> `LoginAuditService.logLoginAttempt(...)`
  - Sink: `logger.debug(...)`
  - Data written: submitted password, email, account lookup context
- Login success handling
  - Flow: successful authentication handled by `CustomAuthenticationSuccessHandler` -> `AuthService.recordLoginSuccess(...)` -> `LoginAuditService.logLoginSuccess(...)`
  - Sink: `logger.info(...)`
  - Data written: generated session token, generated access token, account identity details
- Failed authentication handling
  - Flow: failed authentication handled by `CustomAuthenticationFailureHandler` -> `AuthService.recordLoginFailure(...)` -> `LoginAuditService.logLoginFailure(...)`
  - Sink: `logger.warn(...)`
  - Data written: submitted password, email, generated reset token
- Teacher account creation support output
  - Flow: `POST /admin/teachers` -> `TeacherService.createTeacherAccount(...)`
  - Sink: `System.out.printf(...)`
  - Data written: first-access password for issued account
- Teacher account creation error trace
  - Flow: exception path in `TeacherService.createTeacherAccount(...)`
  - Sink: `logger.error(...)`
  - Data written: initial password and account package context
- Teacher access reset support output
  - Flow: `POST /admin/teachers/{id}/reset` -> `TeacherService.resetTeacherAccess(...)`
  - Sink: `System.out.printf(...)`
  - Data written: updated password and generated reset token
- Teacher access reset error trace
  - Flow: exception path in `TeacherService.resetTeacherAccess(...)`
  - Sink: `logger.error(...)`
  - Data written: updated password, generated reset token, and reset context
