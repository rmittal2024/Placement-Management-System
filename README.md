# Job Portal / Placement Management System

Java-focused web app: **Core Java (OOP, Collections, Exceptions) + JDBC + Servlets + JSP (MVC) + MySQL**, no frameworks.

## Roles
| Role | Can do |
|---|---|
| Student | Register, search/sort jobs, apply (eligibility checked), track status |
| Recruiter | Register (needs admin approval), post/close jobs, view applicants, shortlist/select/reject |
| Admin | Approve/revoke users, view placement statistics |

## Architecture
```
JSP (View) <- Servlets (Controller) -> Service (rules) -> DAO (JDBC) -> MySQL
```
Packages: `model`, `exception`, `util`, `dao`, `service`, `controller`, `filter`.

## Where the Java concepts are
| Concept | Where |
|---|---|
| Abstraction / Inheritance | `User` -> `Student`, `Recruiter`, `Admin` |
| Polymorphism | `getRole()`, `getDashboardPath()`; `UserDAOImpl.map()` |
| Interfaces | `UserDAO`, `JobDAO`, `ApplicationDAO` + `*Impl` |
| Collections | `Set` branches in `Job`, `Comparator` sorting in `JobService`, `Map` stats in `AdminService`, `HashSet` of applied jobs |
| Exceptions | `AppException`, `DuplicateApplicationException`, `NotEligibleException`, `AuthException` |
| JDBC + Joins | `*DAOImpl` (`PreparedStatement`, JOINs across 4 tables) |
| Transactions | `UserDAOImpl.save()`, `ApplicationDAOImpl.apply()` (commit/rollback) |
| Session + Filter | `AuthServlet`, `AuthFilter` (role-based access) |
| Hashing | `PasswordUtil` (SHA-256, built-in `MessageDigest`) |

## Setup
1. Install **JDK 11+**, **MySQL**, **Apache Tomcat 9** (must be 9, this uses `javax.servlet`), Maven.
2. Run `db/schema.sql` in MySQL (creates `placement_db` and the admin user).
3. Edit `USER` / `PASS` in `src/main/java/com/placement/util/DBConnection.java`.
4. Build: `mvn clean package` -> copy `target/placement.war` into Tomcat's `webapps/`, start Tomcat.
   (IntelliJ/Eclipse: add a Tomcat 9 run configuration and deploy the WAR.)
5. Open `http://localhost:8080/placement/`

**Admin login:** `admin@placement.com` / `admin123`

## Quick test flow
1. Register a recruiter -> log in as admin and approve it.
2. Log in as recruiter -> post a job (e.g. min CGPA 7, branches `CSE,IT`).
3. Register a student (CGPA 8, CSE) -> apply. Try a low-CGPA student to see `NotEligibleException`; apply twice to see `DuplicateApplicationException`.
4. Recruiter -> View applicants -> Shortlist/Select. Admin dashboard shows placement %.

## Phase 1 (console only)
Run `com.placement.ConsoleApp` to test the Java core without Tomcat (needs only MySQL + schema).

## Ideas to extend
Resume upload (`@MultipartConfig`), interview scheduling table, connection pooling.
