# 📖 THE MASTER ARCHITECTURAL MANUAL: AI-POWERED JOB APPLICATION TRACKER

This document serves as the definitive, ultimate technical deep-dive into the AI-Powered Job Application Tracker. 
It spans the complete structural blueprint, detailing precisely how every single line of code, framework, and container communicates to form the final product. 

This manual is written to be the ultimate reference architecture. It explains *why* each file exists, *how* it functions under the hood, and *what* code makes it tick.

---

## TABLE OF CONTENTS
1. [The Grand Architecture & Tech Stack](#1-the-grand-architecture--tech-stack)
2. [Infrastructure & Networking (Docker & Nginx)](#2-infrastructure--networking-docker--nginx)
3. [The Database Ecosystem (MySQL)](#3-the-database-ecosystem-mysql)
4. [The Backend Engine (Java Spring Boot)](#4-the-backend-engine-java-spring-boot)
5. [The Artificial Intelligence Engine (Python FastAPI)](#5-the-artificial-intelligence-engine-python-fastapi)
6. [The Frontend Ecosystem (HTML/CSS/JS)](#6-the-frontend-ecosystem-htmlcssjs)
7. [System Workflows: How Data Travels](#7-system-workflows-how-data-travels)
8. [Advanced Operations & Bug Resolutions](#8-advanced-operations--bug-resolutions)

---

## 1. THE GRAND ARCHITECTURE & TECH STACK

We explicitly avoided building a monolith. In a monolithic application, if the AI processing server crashes due to heavy memory load (e.g., parsing an enormous PDF), the entire website goes down. 
To prevent this, the architecture utilizes **Microservices**. We physically divided the system into isolated segments:

1.  **Frontend Node:** Handles the User Interface and Client-Side rendering. Built with Vanilla HTML/JS and Nginx.
2.  **Backend Node:** The strict traffic controller and persistence layer. Built with Java 17 and Spring Boot.
3.  **Database Node:** The raw data vault. Built with MySQL 8.
4.  **AI Node:** The mathematical calculator for Natural Language Processing. Built with Python and FastAPI.

They all communicate over isolated internal Docker network bridges, securing the system from external vulnerabilities.

---

## 2. INFRASTRUCTURE & NETWORKING (DOCKER & NGINX)

The entire project boots up using a single compose file.

### `docker-compose.yml`
This file is the infrastructure automation script. When you run `docker-compose up`, it provisions four virtual environments.
*   **MySQL Service:** Maps port `3307` on your host to `3306` in the container. It uses `volumes` to ensure data survives a shutdown. It specifically runs the `schema.sql` and `seed.sql` on initialization using `/docker-entrypoint-initdb.d/`.
*   **AI Service:** Builds from `./ai-service/Dockerfile`. Runs on port `8000`.
*   **Backend Service:** Builds from `./backend/Dockerfile`. Notice the `depends_on: mysql` block. This ensures Java does not attempt to boot until MySQL is fully healthy, preventing connection crash loops. It injects environment variables like `DB_PASSWORD`, `JWT_SECRET`, and the internal `AI_SERVICE_URL: http://ai-service:8000` so Java knows exactly how to ping Python.
*   **Frontend Service:** Builds from `./frontend/Dockerfile`. Maps the standard web port `80:80`.

### `frontend/nginx.conf`
Nginx is the reverse proxy handling all traffic for your UI files.
**Why it's important:** By default, Nginx protects servers from DDOS attacks by dropping HTTP requests larger than 1MB. 
```nginx
http {
    client_max_body_size 20M; # This line is CRITICAL
    server {
        listen 80;
        location / {
            root /usr/share/nginx/html;
            try_files $uri $uri/ /index.html;
        }
    }
}
```
Without `client_max_body_size 20M`, users trying to upload 5MB graphic-heavy PDF resumes would instantly receive HTTP 413 (Payload Too Large) errors.

---

## 3. THE DATABASE ECOSYSTEM (MYSQL)

SQL was chosen over NoSQL (like MongoDB) because employment tracking is strictly relational. An Application *must* belong to a User. Feedback *must* belong to an Application.

### `database/schema.sql`
This file creates the actual tables.
*   **Users:** `id`, `email`, `password_hash`.
*   **Applications:** `id`, `user_id` (Foreign Key), `company_name`, `status`.
*   **Feedback_Insights:** 
```sql
CREATE TABLE feedback_insights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT UNIQUE NOT NULL,
    polarity DOUBLE,
    subjectivity DOUBLE,
    extracted_weaknesses JSON,
    extracted_strengths JSON,
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
);
```
**Why JSON columns?** We used `JSON` native datatypes for weaknesses and strengths. This allows the backend to store diverse arrays of data without needing complex un-normalized junction tables for every single skill a user might have.

### `database/seed.sql`
This automatically injects test data. We specifically format the JSON insertions as `["System Design", "DSA"]` so our Java backend can parse them identically to a `List<String>`.

---

## 4. THE BACKEND ENGINE (JAVA SPRING BOOT)

This is the largest and most complex module. It lives in `com.jobtracker`. Let's break down the directories.

### `JobTrackerApplication.java`
The entry point. The `@SpringBootApplication` annotation triggers Spring to scan all folders and register components (Services, Controllers, Repositories). It also utilizes `@EnableScheduling` to run background tasks if needed.

### A. The Security Layer (`config/` & `security/`)
Security dictates who is allowed to talk to the Backend.
*   **`JwtUtil.java`**: A utility class containing two massive functions: `generateToken()` and `validateToken()`. It uses `io.jsonwebtoken.Jwts` to cryptographically sign a payload containing the User's Email using the `JWT_SECRET`. 
*   **`JwtFilter.java`**: This class extends `OncePerRequestFilter`. Every single time the HTML/JS frontend makes an API call, this filter intercepts it. It extracts the JWT from the `Authorization` header, validates the cryptographically signed payload, and sets the authenticated user context for the request.
    ```java
    String authHeader = request.getHeader("Authorization");
    if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String jwt = authHeader.substring(7);
        // Validates and extracts user details
    }
    ```
    If it fails, it throws an error before the request ever reaches your Controllers.

### B. The Model Layer (`model/`)
These are JPA Entities. JPA translates Java objects into SQL.
*   **`Application.java`**:
    ```java
    @Entity
    @Table(name = "applications")
    public class Application {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "user_id")
        private User user;
    }
    ```
    This class perfectly mirrors the database. `@ManyToOne` natively tells Spring Boot how to construct SQL Joins.

### C. The Repository Layer (`repository/`)
*   **`ApplicationRepository.java`**:
    ```java
    @Repository
    public interface ApplicationRepository extends JpaRepository<Application, Long> {
        List<Application> findAllByUserId(Long userId);
    }
    ```
    Notice there is no actual logic written. Spring Data JPA uses "Method Name Query Derivation". Simply by naming the method `findAllByUserId`, Spring dynamically generates and executes: `SELECT * FROM applications WHERE user_id = ?`.

### D. The Service Layer (`service/`)
Where business logic actually occurs. 
*   **`AtsService.java`**: This class contains the logic to talk to the Python AI.
    ```java
    RestTemplate restTemplate = new RestTemplate();
    ResponseEntity<AtsResponse> response = restTemplate.postForEntity(AI_SERVICE_URL + "/ats/analyze", request, AtsResponse.class);
    ```
    It constructs an internal HTTP packet and sends it across the Docker bridge to port 8000.
*   **`InsightService.java`**: It loops over all Feedback records, parses the JSON Strings using Jackson `ObjectMapper.readValue()`, counts how many times "Communication" or "System Design" appear, mathematically averages the Polarity floats across weeks, and returning a complex clustered object.
*   **`ApplicationService.java`**: Handles saving and deleting applications. Critically, we implemented cascading logical deletes. 

### E. The Controller Layer (`controller/`)
Controllers are the doors to the outside world.
*   **`ApplicationController.java`**:
    ```java
    @GetMapping
    public ResponseEntity<List<Application>> getApplications(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(applicationService.getApplicationsForUser(user.getId()));
    }
    ```
    The `@AuthenticationPrincipal` magically injects the user object derived from the authenticated JWT token. It routes to the Service, and `@GetMapping` binds it to `/api/applications`.

---

## 5. THE ARTIFICIAL INTELLIGENCE ENGINE (PYTHON FASTAPI)

Python hosts the NLP mathematical models.

### `main.py`
This runs the FastAPI web server. We chose FastAPI over Flask because it strictly validates inputs using Pydantic models and is incredibly fast.

### NLP Sentiment Analysis
When recruiter feedback is posted to Python, it uses `textblob.TextBlob(text)`.
1.  **Polarity:** TextBlob maps adjectives ("terrible", "excellent") to mathematical weights ranging from `-1.0` (Highly Negative) to `1.0` (Highly Positive).
2.  **Subjectivity:** Ranges from `0.0` (Objective facts) to `1.0` (Highly Opinionated). 
3.  **Categorization:** If `polarity > 0.1`, it is labeled "Positive". If `polarity < -0.1`, it is "Negative".
4.  **Keyword Extraction:** We use libraries to find nouns ("Algorithms", "Communication"). If the feedback is Negative, those nouns are mapped directly into the `extractedWeaknesses` array.

### ATS Simulation Algorithm
When the Java backend sends the Resumes text and Job Description to `/ats/analyze`.
1.  **Tokenization:** Python strips all punctuation, capitalizations, and stop-words (like "and", "the").
2.  **Intersection:** It sets the Job Description nouns as a baseline List. It measures how many of those critical nouns exist in the Resume List.
3.  **Score Calculation:** The length of matches divided by the required nouns natively generates the percentage score (0-100%).

---

## 6. THE FRONTEND ECOSYSTEM (HTML/CSS/JS)

We explicitly avoided React or Vue. Standard JS allows ultimate performance and avoids node_modules bloat.

### The Interceptor & Auth Architecture
*   **`js/auth.js`**: When a user logs in via the HTML form, `auth.js` POSTs to `/api/auth/login`. It receives the JWT token back and immediately executes `localStorage.setItem('jobtracker_token', data.token);`. If there is no token, `checkAuth()` instantly redirects the user to `index.html`.
*   **`js/api.js`**: A custom wrapper. 
    ```javascript
    window.apiFetch = async (endpoint, options = {}) => {
        const token = localStorage.getItem('jobtracker_token');
        options.headers = {
            ...options.headers,
            'Authorization': `Bearer ${token}`
        };
        return fetch(`${BASE_URL}${endpoint}`, options);
    };
    ```
    Instead of manually adding the JWT token to 50 different frontend fetches, this master function automatically injects the security header on every request.

### The CSS Design System (`css/`)
We pioneered a high-end variable-based design.
*   **CSS Variables (`base.css`):** By defining `:root { --bg-primary: #1e1e2d; }`, we can change the entire color scheme instantly.
*   **Theme Toggling (`ui.js` & Light Mode):** The JS applies `<html data-theme="light">`. `base.css` listens for `[data-theme="light"] { --bg-primary: #fdfdfd; }` overriding the variables seamlessly.
*   **Glassmorphism (`components.css`):** Achieved using `background: rgba(255,255,255, 0.05);` combined with `backdrop-filter: blur(10px);`. This blurs anything behind the card creating an Apple-style frosted-glass aesthetic.

### Front-End File Parsing (`ats.js`)
**The Problem:** Moving a massive 10MB PDF document via HTTP POST to the server strains network limits and slows down APIs.
**The Solution:** Client-Side Parsing. We embedded `pdf.js`. 
```javascript
const loadingTask = pdfjsLib.getDocument(arrayBuffer);
const pdf = await loadingTask.promise;
const page = await pdf.getPage(1);
const textContent = await page.getTextContent();
```
When a user uploads a PDF in the ATS simulator, their *own web browser* reads the binary code, extracts the strings of texts natively, and then simply sends a 2 Kilobyte raw string to our Java server instead of a 10 Megabyte file!

### Dashboards and Data (`insights.js` & `applications.js`)
We use `window.Chart` (Chart.js) to map the JSON arrays fetched from `apiFetch('/api/insights/summary')` into dynamic `<canvas>` objects. We iterate through the DOM to generate components on the fly (e.g., mapping tabular rows for `table.innerHTML += rowHTML`).

---

## 7. SYSTEM WORKFLOWS: HOW DATA TRAVELS

To completely understand the architecture, track the data of one action: **Parsing Feedback Insight**.

1.  **The Trigger:** The user pastes "John lacked solid System Design knowledge" into the HTML form and hits submit.
2.  **The Frontend Fetch:** `applications.js` grabs the text via `document.getElementById('feedback').value` and calls `apiFetch('/api/applications/1/feedback', { method: 'POST', body: ... })`.
3.  **The Nginx Relay:** The Docker Nginx proxy catches the `/api/` route and violently redirects the TCP packet deeper into the Docker network to `jobtracker-backend:8080`.
4.  **The Java Doorway:** `ApplicationController.java` triggers. It extracts the JWT, identifies the user, and calls `ApplicationService.addFeedback()`.
5.  **The Internal Ping:** Given that it's feedback, Java fires an `RestTemplate.post()` network call containing the feedback string specifically requesting `jobtracker-ai:8000/sentiment`.
6.  **The Python Engine:** `main.py` receives the string. `TextBlob` scores the word "lacked" heavily negatively. It extracts the Noun Phrase "System Design" and slots it into `weakness`. Python returns the JSON to Java.
7.  **The Persistence Saving:** Java converts the Python JSON into a `FeedbackInsight` Object and calls `repository.save()`. Hibernate translates this into an `INSERT INTO feedback_insights` SQL command and writes it physically to MySQL storage disks.
8.  **The UI Response:** Java returns HTTP `200 OK`. `applications.js` receives this and triggers `UI.showToast('Feedback Analyzed!')`, automatically refreshing the DOM list.

---

## 8. ADVANCED OPERATIONS & BUG RESOLUTIONS

In building this, monumental system conflicts were resolved, teaching critical lessons in architecture constraints.

### 1. The Cascading Delete Deadlock Constraint
**The Problem:** You couldn't delete an Application from the UI if the AI had generated Feedback for it. MySQL blocked it instantly.
**The Reason:** Foreign Keys. A `FeedbackInsight` mandates that its parent `Application` must natively exist. 
**The Fix:** Inside `ApplicationService.java`:
```java
@Transactional
public void deleteApplication(Long id) {
    insightRepository.deleteByApplicationId(id); // Destroy children FIRST
    applicationRepository.deleteById(id);        // Then destroy parent
}
```
`@Transactional` forces MySQL to lock the database and commit this *only* if both queries succeed, preventing data corruption.

### 2. The Transparent Gradient CSS Anomaly
**The Problem:** Numbers on the ATS dashboard and Insights page completely vanished in Light Mode, melting seamlessly into the background.
**The Reason:** We were utilizing an advanced CSS command: `-webkit-background-clip: text` layered with a solid color setting of white (`#ffffff`). Because Light Mode forces the underlying app background to become functionally white (`#f4f5f8`), white-on-white text became physically invisible. 
**The Fix:** We stripped the risky WebKit variables completely. By explicitly defining the CSS to track native variables (`color: var(--text-primary)`), the browser inherently knows to switch the font color automatically from White in dark mode to Dark Grey in light mode. We appended specific query string markers like `?v=3` inside `<link href="css/ats.css?v=3">` across the HTML heads to forcefully invalidate legacy browser caching mechanisms.

### Final Takeaway
This Application represents extreme adherence to strict engineering architecture. Separating Database Persistence, API Business Rules, Machine Learning math, and User Interface rendering into isolated Docker nodes ensures that the system is ultimately scalable, crash-resistant, logically sound, and incredibly fast.
