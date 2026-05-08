# 📖 The Definitive Java Backend File-by-File Breakdown

This document provides a comprehensive, surgical breakdown of the entire backend repository. It maps every single `.java` file, grouped by directory architecture, detailing its explicit function within the system.

*(Located at: `backend/src/main/java/com/jobtracker`)*

---

## 1. Root Application
**`JobTrackerApplication.java`**
*   **Purpose**: The ultimate entry point of the backend system. Contains the `public static void main(String[] args)` method. Uses `@SpringBootApplication` to boot up the internal Tomcat server and initialize all dependencies, alongside `@EnableScheduling` to allow the background CRON jobs (email reminders) to run concurrently.

---

## 2. Models (`/model`) [Database Entities]
These files are the physical representations of your MySQL Database tables in Java code (governed by the `@Entity` annotation).
*   **`User.java`**: Maps to the `users` table. Contains credentials (email, hashed password) and acts as the relational parent for applications and resumes.
*   **`Application.java`**: Maps to the `applications` table. Tracks the current status, job title, company name, and timestamps of a specific job application.
*   **`Resume.java`**: Tracks file paths, versions, and metadata of resumes uploaded by the user to the local `uploads/` folder.
*   **`FeedbackInsight.java`**: Stores the processed mathematical JSON resulting from the Python AI sentiment analysis model.
*   **`WeeklyReport.java`**: A historical snapshot mapping table used to store generated weekly performance statistics, allowing users to look back at past weeks' progress.

---

## 3. Repositories (`/repository`) [Database Queries]
Spring Data JPA Interfaces. They contain zero raw SQL string queries; instead, Spring leverages their strict naming conventions (e.g., `findAllByUserId()`) to natively generate optimized SQL dynamically at runtime.
*   **`UserRepository.java`**: Pulls up users and validates existence during Login using `findByEmail()`.
*   **`ApplicationRepository.java`**: Enforces strict `userId` bindings, pulling applications scoped only to the currently logged-in user to prevent data bleeding.
*   **`ResumeRepository.java`**: Handles fetching resume metadata objects, enabling the file download system.
*   **`FeedbackInsightRepository.java`**: Saves and handles deleting the AI insight matrices bound to specific applications.
*   **`WeeklyReportRepository.java`**: Automates fetching snapshot metrics required for generating historical progression UI charts.

---

## 4. DTOs (`/dto`) [Data Transfer Objects]
Used purely for moving data between the Java server and the HTML/JS frontend JSON payloads. They cleanly abstract and strip out sensitive data (like password hashes) before sending anything across the network.
*   **`LoginRequest.java` / `RegisterRequest.java`**: Payload containers for taking data from the HTML form securely into `/api/auth`.
*   **`AuthResponse.java`**: Contains the generated JWT string returned back to the browser upon a successful login.
*   **`ApplicationDto.java`**: Used for cleanly instantiating or updating a structured Job Application from the UI form.
*   **`AtsAnalyzeRequest.java` / `AtsAnalyzeResponse.java`**: Explicit schemas used specifically to transport JSON into the Python AI microservice bridging the Resume Text and Job Descriptions to avoid runtime cast exceptions.
*   **`FeedbackRequest.java`**: The container holding the raw text pasted into the site when invoking the Recruiter Feedback analyzer.
*   **`SentimentResult.java`**: The complex container tracking the nested mapped AI Strengths/Weaknesses tags bounding back from Python's TextBlob module into Java space.
*   **`DashboardStats.java` / `InsightSummaryResponse.java`**: Deeply layered mathematical objects aggregating sums for data vis. The UI's `Chart.js` reads these to spawn pie charts and radar arrays.

---

## 5. Security (`/security`) [Cyber Defenses]
*   **`SecurityConfig.java`**: The literal firewall API policy. Maps exactly which paths are Public (`/api/auth/**`) while enforcing a strict Deny-All rule for any other HTTP request lacking a valid Header token.
*   **`JwtFilter.java`**: Acts as an impenetrable interceptor spanning over every API boundary. Grabs the `Authorization: Bearer <...>` HTTP header, unlocks the JWT string natively, and validates the request logic prior to forwarding traffic into the Controllers.
*   **`JwtUtil.java`**: The cryptography engine. Employs `io.jsonwebtoken` to mathematically sign and hash user payloads specifically mapped against your private, hidden `.env` `JWT_SECRET` key to defeat session hijacking.

---

## 6. Services (`/service`) [Core Business Logic]
The literal brains of the backend handling complex actions. They house 99% of your Java algorithmic processing.
*   **`UserService.java`**: Houses interactions for saving, hashing (via BCrypt), and verifying users logging into the system safely.
*   **`ApplicationService.java`**: Contains custom cascading Database Rules and validation enforcing that developers/users cannot mutate or inspect applications outside of their own user domain.
*   **`AtsService.java`**: The central nervous system for ATS processing. Formats Java objects into HTTP byte streams and shoots them seamlessly over the Docker network (via `RestTemplate` or `WebClient`) squarely at `jobtracker-ai:8000`.
*   **`SentimentService.java`**: Handles routing the recruiter feedback raw strings externally out to Python iteratively to retrieve the strict JSON numbers back for Database mappings.
*   **`DashboardService.java`**: The aggregator. Evaluates massive arrays of Application Status enums from MySQL and filters the exact math of `Rejections vs Interviews` proportions to directly feed the HTML charts.
*   **`InsightService.java`**: Sorts through nested metadata tags mapped to past User apps seeking the most prevalent Strengths/Weaknesses strings to define overarching trends for the Weekly Reports.
*   **`ResumeService.java`**: Handles streaming massive chunks of File data. Reads Multi-Part requests, parses bytes to the Native local hard disk (`uploads/` mapping safely), saves references to MySQL, and flushes output streams straight back when users trigger file downloads.
*   **`EmailService.java`**: Integrates rigidly to Java Mail/Jakarta defaults to securely log in to SMTP portals (Gmail/Outlook) using `.env` parameters to distribute real HTML reminder matrices.

---

## 7. Controllers (`/controller`) [API Entrypoints]
The literal gateways to the backend environment, directly bound to API endpoints.
*   **`AuthController.java`**: Routes `POST /api/auth/register` alongside `/login`. Serves JWT token responses.
*   **`ApplicationController.java`**: Master API orchestrating standard Job Tracker traffic via `GET`, `POST`, `PUT`, `DELETE` mapped over `api/applications`.
*   **`AtsController.java`**: Houses the trigger endpoint bound natively to the ATS Simulator UI Button.
*   **`DashboardController.java`**: Responsible for the main Statistics UI response layer via exactly hitting `/api/dashboard/stats`.
*   **`InsightController.java`**: Exposes arrays specifically handling the radar logic maps returning on `api/insights`.
*   **`ResumeController.java`**: The payload endpoint exposing `POST /upload`. Built specifically to ingest massive unencoded HTTP streams of PDF/images (using `@RequestParam MultipartFile`) directly into memory array stacks.

---

## 8. Schedulers (`/scheduler`) [Background Automation Timers]
*   **`ReminderScheduler.java`**: The hidden clock. Automatically executing periodically against the Database utilizing cron-driven `@Scheduled` logic. Scans for applications that haven't shifted statuses in `<X>` days and automatically boots up the `EmailService.java` logic to ping the user entirely autonomously.
