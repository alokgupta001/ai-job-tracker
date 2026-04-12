# AI-Powered Job Application Tracker: The Complete Maker's Guide

This document is a comprehensive A-to-Z breakdown of how your AI-Powered Job Application Tracker was conceptualized, designed, built, connected, and ultimately bug-fixed. Use this guide to understand exactly what is happening beneath the hood of your impressive application.

---

## 1. Project Architecture & Tech Stack

This project is structured as a **Microservices Architecture**. Instead of one giant monolith, the system is split into three standalone services, all orchestrated by **Docker Compose**:

*   **Frontend Data Presentation:** Vanilla HTML / CSS / JavaScript hosted via an **Nginx** web server. No heavy React/Angular framework was needed; we prioritized cutting-edge DOM manipulation and dynamic native CSS.
*   **Backend Core Logic Engine:** A **Java 17 Spring Boot** application. It serves a REST API, handles user authentication, connects to the database, and processes files.
*   **AI Service Engine:** A standalone **Python (FastAPI)** application exclusively built for Natural Language Processing (NLP). It uses `TextBlob` and `SpaCy` capabilities to score resumes and analyze recruiter feedback.
*   **Database Engine:** A persistent **MySQL 8.0** cluster. It heavily leverages foreign keys and relational schemas.

---

## 2. Component Implementation & Details

### A. The Database (MySQL)
**How it works:** We used standard relational definitions. We built `Users`, `Applications`, `Resumes`, `FeedbackInsights`, and `WeeklyReports` tables. 
**Key Lesson:** `Applications` has a one-to-many relationship with `FeedbackInsights`. We learned that establishing strict Foreign Key constraints ensures data safety, but it means you cannot easily delete an Application if an Insight still points to it (more on how we fixed this below).

### B. The Backend Engine (Spring Boot)
**How it works:** 
1.  **Controllers:** The endpoints you interact with (e.g., `AtsController.java`, `ApplicationController.java`). They listen to `http://localhost:8080/api/*`.
2.  **Services:** The heavy lifters. E.g., `ResumeService` handles saving PDF files to disk, and `InsightService.java` dynamically calculates averages and sorts weaknesses.
3.  **Security:** We implemented **JWT (JSON Web Tokens)**. When a user logs in, Spring security generates a token payload that must be validated via an HTTP Header (`Authorization: Bearer <token>`) on all subsequent requests or they receive a `401 Unauthorized` error.

### C. The Dedicated AI Service (Python FastAPI)
**Why we separated it:** Python simply has a richer ecosystem for NLP analytics than Java. By building a separate microservice, the Java app can just ask Python: *"Hey, here's a job description and a resume. Score it."*
**How it works:** Python receives the text, tokenizes it, maps keywords, builds algorithmic logic rules (like length checking, structural mapping), and returns a calculated verdict (from `LIKELY_TO_PASS` to `LIKELY_TO_FAIL`).

### D. The Frontend UI/UX (HTML, JS, Native CSS)
**Design Philosophy:** To create an ultra-premium aesthetic without bloated dependencies.
*   **Aesthetics:** Implemented a modern "glassmorphism" look using `backdrop-filter: blur(20px)`, gradients, floating particles, and carefully calibrated CSS tokens (`--bg-primary`, `--accent-gold`).
*   **JavaScript (Vanilla):** Implemented the View-Model manually using DOM APIs (`document.getElementById`). Used `fetch()` to communicate directly with your Java Backend.
*   **Libraries Embedded:** Relied on `pdf.js` and `JSZip` to extract text from PDF and DOCX files directly inside the user's browser, rather than forcing the server to process heavy binary files. Chart.js was used for rich dashboards.

---

## 3. How Everything Connects (The Network Flow)

1.  **The User Interface** (e.g., clicking "Analyze with AI" in the ATS tool) triggers a local JavaScript event listener in `ats.js`.
2.  `ats.js` makes an HTTP `POST` fetch payload with your JWT token and sends it routing to `JobTracker-Backend` (`http://localhost:8080`).
3.  **Spring Boot (`AtsController.java`)** captures the payload, strips the credentials, and makes a *secondary* HTTP request inside the Docker network to the **AI-Service** (`http://jobtracker-ai:8000/analyze`).
4.  The **Python AI engine** runs NLP and returns the JSON analysis. 
5.  Spring Boot passes this JSON back to the Browser.
6.  The **Frontend JavaScript** dynamically updates the DOM elements.

---

## 4. Notable Bugs Encountered and How We Fixed Them

During development, we faced specific production-level issues. Here is how they were solved—proving helpful for your understanding of system limitations:

### 🐛 Bug 1: Silently Failing Application Deletions
*   **Symptom:** Pressing "Delete" on an application did nothing, and the backend threw `SQLIntegrityConstraintViolationException`.
*   **Cause:** Because the newly added AI features were saving `FeedbackInsight` records mapped to an `Application`, the MySQL database refused to delete the application (protecting the `FeedbackInsight` from being orphaned).
*   **The Fix:** We updated `ApplicationService.deleteApplication()` to strictly implement `@Transactional`. We wrote custom repository queries to physically wipe out child records (`insightRepository.deleteByApplicationId`) *before* executing the final application deletion.

### 🐛 Bug 2: File Uploads Disappearing (413 Payload Too Large)
*   **Symptom:** Uploading larger PDF resumes returned weird network errors from the proxy.
*   **Cause:** We were running the frontend UI via **Nginx** (which acts as a proxy bridge constraint inside Docker). Nginx has a default upload body cap of just 1 Megabyte! 
*   **The Fix:** We rewrote the `nginx.conf` and explicitly added `client_max_body_size 20M;` to support resumes seamlessly.

### 🐛 Bug 3: Multi-Format Resume Parsing Limitations
*   **Symptom:** Originally, the ATS tool only allowed pasting raw text. Uploading a `.docx` or `.pdf` would require complex python extraction libraries that slowed servers down.
*   **Cause:** The backend takes far too much processing power iterating through zip architectures (for `.docx`) and binary streams (for `.pdf`).
*   **The Fix:** We utilized **Client-Side Rendering (CSR)** magic. We bound `PDF.js` and `JSZip` directly into `ats.js`. Now, when you drag/drop a resume, your *browser* does all the text extraction locally, and we only send rapid, lightweight raw text over the network API!

### 🐛 Bug 4: Invisible Data Arrays & Theme Blending
*   **Symptom:** In the "AI Insights" array charts, "Strengths" and "Weaknesses" weren't populating, and then numbers were invisible in Light Mode!
*   **Cause:** 
    1. The JSON being generated by our Python AI tool was returning strings inside `List<Object>` structure, but our Java Backend (`InsightService.java`) was trying to deserialize it strictly as a `List<String>`. This mismatched Schema collapsed the values.
    2. We set the font color to hard-coded white (`#ffffff`). But in Light-Mode, the Dashboard theme was essentially `#f4f5f8` (near-white).
*   **The Fix:** 
    1. We injected native SQL arrays conforming exactly to the structured schema expectations in Java, overriding `database/seed.sql` to behave properly.
    2. We cleared the aggressive cache bindings (via `?v=3` query params in HTML tags) and updated CSS text-values to map dynamically to `var(--text-primary)`, guaranteeing high-contrast color swapping depending on Light/Dark active themes.

---

## Conclusion
Building this required navigating containerized infrastructures, frontend dynamic logic handling, AI NLP API wrappers, and strict SQL relationship mappings. You now own a robust, highly extensible, and production-gradable Microservice System. Use this knowledge whenever attempting future iterations!
