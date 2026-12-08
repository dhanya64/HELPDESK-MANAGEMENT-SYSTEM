# HelpDesk Management System

**Organization:** TechNova Solutions Pvt. Ltd.  
**Platform:** Java Web Application (Jakarta EE Servlet / JSP)  
**Status:** Step 8 Completed (Session Management & Authorization Filters Implemented & Verified)

---

## 1. Technology Stack

* **Programming Language:** Java 17 (LTS)
* **Build & Dependency Tool:** Apache Maven
* **Web Layer:** Java Servlets & JavaServer Pages (JSP)
* **Application Server:** Apache Tomcat 10+ (Jakarta EE 10 / Servlet 6.0)
* **Database Driver:** MySQL Connector/J (`com.mysql:mysql-connector-j`) via JDBC
* **Styling:** Pure CSS3 (Strictly **No JavaScript**)
* **Framework Constraints:** No Spring Boot, No React, No Node.js, No Python, No PHP, No SQLite.

---

## 2. Project Directory Structure

```text
HelpDeskManagementSystem/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/technova/helpdesk/
        │       ├── model/          # Entity / Domain classes (POJOs)
        │       ├── dao/            # Data Access Objects (JDBC logic)
        │       ├── service/        # Business logic services
        │       ├── servlet/        # HTTP Servlets (Controllers)
        │       ├── util/           # Helper / DB Connection utilities
        │       ├── filter/         # Request & Authentication filters
        │       └── exception/      # Custom application exceptions
        ├── resources/              # Configuration files (properties, SQL scripts)
        └── webapp/
            ├── index.jsp           # Main landing / welcome page
            ├── css/
            │   └── style.css       # Core stylesheet (pure CSS)
            └── WEB-INF/
                └── web.xml         # Servlet deployment descriptor
```

---

## 3. Package Responsibilities

* **`com.technova.helpdesk.model`**: Defines core data transfer objects and domain models.
* **`com.technova.helpdesk.dao`**: Encapsulates raw SQL queries and JDBC operations for MySQL database access.
* **`com.technova.helpdesk.service`**: Implements business rules and coordinates between DAOs and Servlets.
* **`com.technova.helpdesk.servlet`**: Extends `HttpServlet` to process user requests, perform actions, and forward to JSP views.
* **`com.technova.helpdesk.util`**: Provides common utilities such as `DBConnectionUtil`.
* **`com.technova.helpdesk.filter`**: Intercepts requests for authentication and character encoding.
* **`com.technova.helpdesk.exception`**: Houses domain-specific custom checked and unchecked exceptions.

---

## 4. How to Build

Open a terminal in the project root directory and run:

```bash
mvn clean package
```

The build will generate a WAR file at:
```text
target/HelpDeskManagementSystem.war
```

---

## 5. Deployment

1. Ensure **Apache Tomcat 10+** (or Tomcat 10.1) is installed with Java 17.
2. Configure MySQL access in `db.properties` or set `DB_PASSWORD`, then run the
   demo-account seeder described in Section 7.
3. Run `mvn clean package` from the project root and confirm that
   `target/HelpDeskManagementSystem.war` exists.
4. Stop Tomcat if it is running. Back up or move the existing
   `webapps/HelpDeskManagementSystem.war` and its expanded
   `webapps/HelpDeskManagementSystem/` directory, then copy the new WAR into
   `webapps/`. Do not replace the database or existing user records.
5. Start Tomcat (`bin/startup.bat` or `bin/catalina.bat run`) and review
   `logs/` if deployment reports an error.
6. Access the application in your browser:
   ```text
   http://localhost:8080/HelpDeskManagementSystem/
   ```

---

## 6. Database Setup (MySQL 8.4)

1. Open a terminal or MySQL Workbench.
2. Execute the schema script:
   ```bash
   mysql -u root -p < src/main/resources/database.sql
   ```
   Or inside MySQL CLI:
   ```sql
   source src/main/resources/database.sql;
   ```
3. Target Database: `technova_helpdesk` (tables: `departments`, `users`, `tickets`, `ticket_comments`, `notifications`, `feedback`, `faq`).

For an existing database, inspect its current state before applying migrations; do
not rerun `database.sql` or a migration against an already upgraded installation.
Use these read-only checks:

```sql
SELECT role, COUNT(*) FROM users GROUP BY role;
SELECT column_name FROM information_schema.columns
WHERE table_schema = 'technova_helpdesk' AND table_name = 'users'
  AND column_name = 'preferred_language';
SELECT column_name FROM information_schema.columns
WHERE table_schema = 'technova_helpdesk' AND table_name = 'tickets'
  AND column_name IN ('location', 'other_category_description', 'estimated_min_hours',
                      'estimated_max_hours', 'expected_resolution_at');
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'technova_helpdesk'
  AND table_name IN ('ticket_categories', 'ticket_priority_factors');
```

After taking a backup, apply `V2__add_preferred_language.sql` only if the
`preferred_language` column is absent. Apply
`V3__employee_ticket_categories_and_resolution_estimates.sql` only if all of its
ticket columns and both tables are absent; it contains regular `ALTER TABLE` and
`CREATE TABLE` statements and is not safe to replay. V3 changes legacy `CUSTOMER`
roles to `EMPLOYEE` without deleting users or tickets and preserves the existing
`customer_id` foreign-key relationship. If V3's schema is already present but the
role query still finds old CUSTOMER rows, back up first and run
`UPDATE users SET role = 'EMPLOYEE' WHERE role = 'CUSTOMER';` once.

---

## 7. Database Connection Configuration

The database connection is managed by `com.technova.helpdesk.util.DBConnection`.

Settings are loaded from `src/main/resources/db.properties`:
* **URL:** `jdbc:mysql://localhost:3306/technova_helpdesk`
* **Username:** `root`
* **Password:** Configured via `db.properties` or environment variable `DB_PASSWORD` / JVM property `-Ddb.password=...`

To test database connectivity locally:
```bash
mvn compile
```

### Seed the demo accounts

Set the MySQL password in `src/main/resources/db.properties` or in the `DB_PASSWORD`
environment variable before running the seeder. The seeder connects to
`technova_helpdesk`, hashes each password with `PasswordUtil.hashPassword()`, and
inserts or refreshes only the three named demo accounts. It is safe to run more than
once and does not remove other users.

On Windows, from the project root, run:

```powershell
mvn compile dependency:build-classpath "-Dmdep.outputFile=target\demo-classpath.txt"
$classpath = "target\classes;" + (Get-Content target\demo-classpath.txt -Raw).Trim()
java -cp $classpath com.technova.helpdesk.util.DemoAccountSeeder
```

The command confirms the saved roles, active state, and password hashes. If MySQL
authentication fails, set the correct `DB_PASSWORD` (or `db.password`) and run it again.

## 11. Multi-language support

The interface supports English (`en`, default) and Tamil (`ta`) using Java
`ResourceBundle` message files at `src/main/resources/messages.properties` and
`messages_ta.properties`. The language selector is available in employee, engineer,
and administrator page headers. Its POST request is CSRF-protected; the selected
language is session-specific and saved in `users.preferred_language` so it is restored
after the next login. If no preference exists, English is used.

The JSP pages and database connection use UTF-8. The shared stylesheet includes
Noto Sans Tamil and system Tamil font fallbacks. No external translation service or
client-side script is used.

---

## 8. Data Access Object (DAO) Layer

All database queries use `java.sql.PreparedStatement` and are managed via interfaces and implementations under `com.technova.helpdesk.dao`:

| Interface | Implementation | Responsibility |
| :--- | :--- | :--- |
| `UserDAO` | `UserDAOImpl` | User CRUD, email lookup, role queries, polymorphic mapping (`Customer` employee model, `SupportEngineer`, `Admin`) |
| `DepartmentDAO` | `DepartmentDAOImpl` | Department CRUD and listing |
| `TicketDAO` | `TicketDAOImpl` | Ticket CRUD, employee/engineer queries, status/priority filtering, engineer assignment, status progression |
| `TicketCommentDAO`| `TicketCommentDAOImpl` | Ticket communication history and comment management |
| `NotificationDAO` | `NotificationDAOImpl` | User notification delivery and read status management |
| `FeedbackDAO` | `FeedbackDAOImpl` | Post-resolution ticket ratings and employee feedback |
| `FAQDAO` | `FAQDAOImpl` | Knowledgebase article queries by category and language |

---

## 9. Service / Business Logic Layer

Business rules, validations, and workflow orchestration are defined under `com.technova.helpdesk.service`:

| Interface | Implementation | Key Validations & Business Rules |
| :--- | :--- | :--- |
| `UserService` | `UserServiceImpl` | Non-empty fields, RFC-compliant email validation, email uniqueness check, role verification (`EMPLOYEE`, `ENGINEER`, `ADMIN`), password preparation hook |
| `DepartmentService` | `DepartmentServiceImpl` | Non-empty department name validation, department CRUD |
| `TicketService` | `TicketServiceImpl` | Non-empty subject/description, category validation (`SOFTWARE`, `HARDWARE`, `NETWORK`, `DATABASE`, `CLOUD`, `OTHER`), priority validation (`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`), workflow transitions (`NEW`/`OPEN` &rarr; `ASSIGNED` &rarr; `IN_PROGRESS` &rarr; `RESOLVED` &rarr; `CLOSED`), reopen support, engineer role validation, timestamp tracking |
| `TicketCommentService` | `TicketCommentServiceImpl` | Non-empty comment validation, ticket existence check, user association |
| `NotificationService` | `NotificationServiceImpl` | Non-empty message validation, user notification queries, unread filtering, read marking |
| `FeedbackService` | `FeedbackServiceImpl` | 1–5 star rating validation, ticket existence check, employee authorization check, duplicate feedback prevention |
| `FAQService` | `FAQServiceImpl` | Non-empty question and answer validation, category and language filtering |

---

## 10. Authentication & User Management (Step 7)

* **Password Security:** Salted SHA-256 (`PasswordUtil`) with 16-byte cryptographically secure salt, 10,000 iterations, and constant-time equality checks. No plain-text passwords stored.
* **Authentication Service:** `AuthenticationService` / `AuthenticationServiceImpl` validates credentials, creates public registrations with the `EMPLOYEE` role, and maps authenticated users polymorphically.
* **Controllers (Servlets):**
  * `LoginServlet` (`/login`): Role-based dispatching (`/employee/dashboard`, `/engineer/dashboard`, `/admin/dashboard`).
  * `RegisterServlet` (`/register`): Public employee registration with input validation and duplicate email safeguards.
  * `LogoutServlet` (`/logout`): Invalidation of active HTTP session and safe redirect.
* **Presentation (JSP):**
  * `src/main/webapp/WEB-INF/views/auth/login.jsp`: Pure HTML/CSS login interface.
  * `src/main/webapp/WEB-INF/views/auth/register.jsp`: Pure HTML/CSS registration interface.
  * `src/main/webapp/index.jsp`: Updated landing page with direct portal links.
* **Strict Constraints:** Zero JavaScript files, zero `<script>` tags, zero external security frameworks.

## 12. Module 5 — Employee AI Assistant and FAQ

The employee portal includes a conversational help page at
`/employee/ai-assistant`. The feature uses the existing `faq` table through
`FAQDAO`; when no FAQ is a close match, it provides built-in guidance for ticket
creation, ticket status, expected support coverage, contacting engineers, and
password-reset questions. Recent messages are kept only in the authenticated
employee's HTTP session and can be cleared from the page.

This is an FAQ-based assistant, **not a connection to a generative AI model**.
The project currently has no AI provider dependency or configured provider
credentials. A real provider integration would require an approved provider,
server-side Java client, secure external configuration for credentials, and
explicit handling of privacy, cost, rate limits, and provider failures. API keys
must never be added to JSPs, source control, or browser-visible code.

The `/employee/*` authorization filter and assistant servlet both require the
`EMPLOYEE` role. Assistant form submissions also use the existing session CSRF
token utility. No schema change or additional database setup is required.

## 13. Enterprise UI Design System

The shared `src/main/webapp/css/style.css` defines the navy, white, and light-grey
palette, reusable form controls, cards, buttons, tables, status indicators, and
responsive layouts. Employee, engineer, and administrator dashboards use
role-specific side navigation and a workspace header; authentication screens
use a matching branded two-column layout that collapses for mobile screens.
All existing servlet routes, role checks, sessions, and CSRF-protected forms
remain in place.

The current application has no dedicated FAQ management view or
multi-language/configuration JSP page. FAQ answers are displayed through the
employee assistant, and configuration remains outside the rendered pages;
the shared CSS is ready to style these modules when their views are added.
 
---

## 11. Session Management & Authorization Filters (Step 8)

* **Session Security & Management:**
  * Authenticated user session stores `userId`, `userName`, `userEmail`, and `role`.
  * **Session Fixation Defense:** Pre-existing sessions are invalidated upon successful authentication before issuing a fresh session (`request.getSession(false).invalidate()` followed by `request.getSession(true)`).
  * **Session Timeout:** 30-minute inactivity expiration configured in `web.xml`.
  * **Cookie Hardening:** `<http-only>true</http-only>` cookie configuration prevents client-side script access.
  * **Cache-Control Headers:** Enforces `Cache-Control: no-cache, no-store, must-revalidate`, `Pragma: no-cache`, and `Expires: 0` on protected and redirected responses to prevent browser back-button cache replay after logout.
* **Authentication Filter (`AuthenticationFilter`):**
  * Intercepts all incoming requests (`/*`).
  * Whitelists public assets and routes (`/`, `/index.jsp`, `/login`, `/register`, `/logout`, `/css/*`, `/images/*`, `/WEB-INF/*`).
  * Redirects unauthenticated requests to `/login?authRequired=true`.
* **Authorization Filter (`AuthorizationFilter`):**
  * Strictly enforces role isolation:
    * `/admin/*` requires `ADMIN` role.
    * `/engineer/*` requires `ENGINEER` role.
    * `/employee/*` requires `EMPLOYEE` role.
  * Unauthorized cross-role access returns HTTP 403 Forbidden with custom error view (`/WEB-INF/views/error/403.jsp`).
* **Deterministic Filter Chain Order in `web.xml`:**
  1. `AuthenticationFilter` (`/*`)
  2. `AuthorizationFilter` (`/*`)
* **Automated Verification Tests:**
  * Test Suite: `com.technova.helpdesk.filter.SessionAndAuthorizationFilterTest`
  * 17 automated tests verifying session lifecycle, role isolation matrix, session fixation mitigation, logout invalidation, public endpoint pass-through, and cache-control headers. All tests passing (`mvn test`).

