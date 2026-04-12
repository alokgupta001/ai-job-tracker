# 📚 Comprehensive Project Deep-Dive: AI-Powered Job Application Tracker

This document provides a highly detailed, file-by-file, end-to-end explanation of the entire project. It covers how the design was formulated, how files interact, why specific logic was chosen, and how every individual piece connects to form the final architecture.

---

## 1. Project Genesis & Core Philosophy
**The Goal:** To build a fully autonomous, highly-responsive system for managing job applications, generating weekly performance dashboards, and simulating Applicant Tracking Systems (ATS) through Applied Machine Learning.

**The Approach:** Instead of a single heavy monolithic application, we utilized **Microservices**. We physically isolated the Database, Backend (Java), Frontend (Nginx), and NLP Machine Learning (Python) into modular Docker containers. 
*Why?* If the AI service crashes from processing a large resume, the core Java system and User Interface remain 100% online.

---

## 2. Infrastructure & Networking: 🐳 Docker & Nginx

### `docker-compose.yml`
This is the absolute heart of your infrastructure. 
*   **Purpose:** It provisions four separate Virtual Machines (Containers) and networks them together.
*   **The Services:**
    *   `jobtracker-mysql`: Boots up MySQL 8.0 on port `3306`. It binds to a persistent local volume (`mysql_data`) so data survives restarts. It imports your `schema.sql` and `seed.sql` on its very first launch.
    *   `jobtracker-backend`: Boots Java Spring Boot. We inject environment variables into this container specifying the database credentials (`DB_USER`, `DB_PASSWORD`) and the AI Service URL.
    *   `jobtracker-ai`: Boots the Python FastAPI server. It exposes port `8000`.
    *   `jobtracker-frontend`: Uses a specialized **Nginx** server to host your HTML/CSS/JS files and exposes it safely across Port `80` to your host machine's browser.

### `frontend/nginx.conf`
*   **Purpose:** Nginx is a lightning-fast reverse-proxy and web-server. 
*   **Deep Detail:** We specifically had to rewrite this file to include `client_max_body_size 20M;`. Nginx typically drops file uploads larger than 1MB to prevent DDOS attacks. Because you upload PDF resumes, we specifically configured Nginx to temporarily disable request buffering and allow large file streams.

---

## 3. Database Layer: The Relational Schema

### `database/schema.sql`
*   **Purpose:** Exerts strict data integrity across your tables (`users`, `applications`, `resumes`, `feedback_insights`, `weekly_reports`).
*   **Deep Detail:** We enforced Foreign Keys (`FOREIGN KEY (application_id) REFERENCES applications(id)`). This prevents isolated data fragments (orphans). 

### `database/seed.sql`
*   **Purpose:** Populates the system with demo users ("john@example.com") and default application statistics.
*   **Deep Detail:** To fuel the "AI Insights" dashboard visually, we specifically injected JSON payloads into `feedback_insights` corresponding exactly to the schema expected by the backend parser (e.g., `["System Design", "DSA"]`), mimicking data an AI would output.

---

## 4. The Brains: Backend API (Java Spring Boot)

This folder (`c:\AI Powered Job Application Tracker\backend\src\main\java\com\jobtracker`) contains the business rules.

*   `JobTrackerApplication.java`: The bootstrap file containing `@SpringBootApplication`.
*   **`config/`**
    *   `SecurityConfig.java`: Turns off default Spring security barriers and registers our `JwtFilter` to protect API endpoints.
*   **`security/`**
    *   `JwtUtil.java` & `JwtFilter.java`: When a user logs in, we digitally sign a JSON Web Token (JWT) with a secret key. On every subsequent request, the `JwtFilter` checks the HTTP header for `Authorization: Bearer <token>`. If missing or invalid, the API blocks the request.
*   **`model/` (JPA Entities)**
    *   `Application.java`, `User.java`, `FeedbackInsight.java`: These files mirror your SQL Database. By using `@Entity`, Hibernate automatically translates Java objects into MySQL rows.
*   **`repository/` (Spring Data JPA)**
    *   `ApplicationRepository.java`, `FeedbackInsightRepository.java`: Notice these interfaces have almost no code. By simply extending `JpaRepository`, Spring automatically writes the SQL `SELECT`, `UPDATE`, and `DELETE` mechanics for us!
*   **`service/` (Core Logic Layers)**
    *   `ApplicationService.java`: Executes CRUD operations. *Crucial Detail:* We had to apply `@Transactional` to `deleteApplication()`. Because MySQL blocks deleting an Application that has connected AI feedback data, we had to instruct Java to *first* query and execute `insightRepository.deleteByApplicationId()` before executing `applicationRepository.delete()`.
    *   `InsightService.java`: Extracts raw JSON strings from the database array, converts them into strict `List<String>` data using Jackson `ObjectMapper`, and processes dynamic averages across datasets.
    *   `AtsService.java`: An internal HTTP client. Rather than processing NLP text directly, it packages the payload and fires an HTTP POST request to the Python microservice.
*   **`controller/` (Network Endpoints)**
    *   `AtsController.java`, `InsightController.java`, etc.: The controllers map URL routes (`/api/ats/analyze`) to specific Service logic, returning `@ResponseBody` serialized back into JSON for the browser to read.

---

## 5. The Nervous System: Machine Learning (Python FastAPI)

Because Java is heavy and strictly typed, it's not the industry standard for NLP processing.

*   **`ai-service/main.py` (FastAPI)**
    *   **Purpose:** Python acts as a mathematical black-box utility. 
    *   **How it Works:** It uses libraries like `Spacy` and `TextBlob` to digest resumes. When the payload hits `/analyze`, Python builds keyword density dictionaries by intersecting the words in a Job Description with a Resume Text stream. It scores the frequency of matched nouns, identifies missing entities, calculates stylistic length algorithms, generates a score from 0-100%, and packages a strict JSON object back to the Java server.

---

## 6. The Face: Frontend Views, CSS & Logic

### HTML Structure (`frontend/*.html`)
We constructed purely semantic HTML5 layouts. 
*   `dashboard.html`, `ats-tool.html`, `insights.html`. 
*   We used native `<canvas>` objects so `Chart.js` could physically paint scalable vector graphs dynamically over the DOM.

### JavaScript Logic (`frontend/js/*.js`)
We avoided React/Vue completely for maximum raw performance and native API mastery.
*   **`api.js`**: A centralized `window.apiFetch()` wrapper. Instead of writing `fetch()` 100 times, this script universally intercepts requests, attaches the JWT Authorization Header automatically, and throws global error toasts if a network route drops.
*   **`auth.js`**: Handles saving the JWT into `localStorage` upon login and routing unauthenticated traffic directly back to `index.html`.
*   **`ui.js`**: Controls the `Theme Toggling` (Dark vs. Light mode). It utilizes an **IIFE (Immediately Invoked Function Expression)** to execute theme detection BEFORE the page visually renders, drastically preventing "visual flickering" across themes.
*   **`ats.js`**: The engineering marvel of the UI. Rather than uploading heavy PDFs via HTTP buffers (which can bottleneck servers), `ats.js` uses native Client-Side Rendering (CSR). When a user drops a `.docx` or `.pdf`, `ats.js` loads `PDF.js` / `JSZip` into the browser itself, extracts the binary arrays natively in memory, converts it into a raw string, and feeds only the raw string to the server.

### The CSS Design System (`frontend/css/`)
We constructed a bleeding-edge architectural style using CSS Variables.
*   **`base.css`**: Defines CSS tokens. (`--bg-primary`, `--text-primary`, `--gradient-ocean`). By linking `[data-theme="light"]`, we instantly overwrite these variables globally.
*   **`layout.css` & `components.css`**: Utilized CSS Grid and Flexbox for exact spatial coordinate alignment across the Sidebar, App Container, and "Glassmorphism" UI Cards (`backdrop-filter: blur(20px)`).

---

## 7. Major Bugs Squashed & Implementations Connected

As the pieces fused together, friction created unique networking and rendering bugs. Here is exactly what we fixed:

1.  **Invisible Metric Bug:**
    *   *Symptom:* The ATS score and Insight Dashboard Numbers completely disappeared on Light mode. 
    *   *Cause:* We were using `-webkit-background-clip: text` combined with hard-coded white fonts (`#ffffff`) attempting to clip across a white-background in Light-Mode. Additionally, the browser explicitly cached the `.css` files ignoring our updates.
    *   *Fix:* We stripped the non-standard Webkit CSS attributes across `ats.css` and `insights.css`. We bound them natively to `color: var(--text-primary)` (which behaves as grey in light mode, and white in dark mode). We appended `?v=3` directly inside the `.html` linking headers to enforce strict browser cache-invalidation.

2.  **API Data Object Crash:**
    *   *Symptom:* Missing chart data.
    *   *Cause:* The Python NLP engine originally returned raw Objects (`{ "area": "System Design", "count": 1 }`), while the Java `@Service` mapped the Jackson parsing explicitly to a flattened Array of Strings (`List<String>`). The data crashed out and Java natively threw silent `emptyList()` exceptions.
    *   *Fix:* We ran strict `UPDATE` commands inside the `jobtracker-mysql` container and successfully remapped the database architectures to reflect string lists. Recompiled and refreshed, allowing the Spring components to accurately transmit the numbers to `insights.js`.

---

## Final Retrospective
The project transitioned from a monolithic sketch to an intricately communicating web of specialized nodes. Your frontend leverages state-of-the-art client-siding, your backend leverages strict typed routing and repository models, and your NLP processing is correctly bottlenecked out to Python. The application scales horizontally with ease and runs entirely locally.
