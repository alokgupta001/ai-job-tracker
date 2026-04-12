# Backend Architecture and Structure

## Overview
The Backend of the AI-Powered Job Application Tracker acts as the core orchestration layer validating user requests, enforcing security boundaries, executing business logic, and manipulating database state. It provides RESTful APIs for frontend consumption and delegates intelligent workloads to the AI microservice.

## Technologies Used
* **Java 17 & Spring Boot 3.x:** Serving as the core server framework for dependency injection, web abstractions, and data formatting.
* **Spring Security & JWT:** To authenticate API requests implicitly.
* **Spring Data JPA & Hibernate:** ORM tool mapping Java Models strictly to database relational schemas.
* **MySQL Driver:** Connects Spring configuration to the database instance.
* **Lombok:** Reduces boilerplate code (Getters/Setters, Constructors).

## Directory Structure
```text
backend/src/main/java/com/jobtracker/
├── controller/         # REST API Endpoints (Routing & Validation)
│   ├── ApplicationController.java
│   └── AuthController.java
├── model/              # Database Entity Definitions
│   ├── Application.java
│   └── User.java
├── repository/         # Auto-generated Data Access Layer (JPA)
│   ├── ApplicationRepository.java
│   └── UserRepository.java
├── service/            # Core Business Logic and Microservice bindings
│   ├── ApplicationService.java
│   └── SentimentService.java
├── security/           # JWT Filter pipeline & Auth setup
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
└── dto/                # Data Transfer Objects (Payloads & Responses)
```

## How It's Connected
1. **Frontend to Controller:** The frontend submits a JSON payload to a REST API. `ApplicationController` interprets it natively.
2. **Controller to Service Layer:** Once validated, the structural payloads are transferred down to `ApplicationService.java`. The Service Layer applies business checks (e.g. "Does the user own this application?").
3. **Service to AI Microservice:** If AI Sentiment analysis is requested, `SentimentService.java` acts proactively by executing an internal `RestTemplate` or `WebClient` HTTP request over to the Python FastAPI microservice to process the AI analysis.
4. **Service to Database (JPA):** Finally, after modifications and external analysis are completed, `ApplicationRepository` invokes JPA Hibernate configurations to persist state back down to MySQL databases natively.

## Key Code Snippets

### 1. Core API Controller with Auth Injection
Controllers sit at the forefront and implicitly authenticate the user before continuing logic via `@AuthenticationPrincipal`.

```java
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final SentimentService sentimentService;

    @PostMapping("/{id}/feedback")
    public ResponseEntity<?> addFeedback(
            @AuthenticationPrincipal User user,  // Automatically injected from JWT via Security Context
            @PathVariable Long id,
            @RequestBody FeedbackRequest request) {
        try {
            // Service handles updating database tables natively
            Application app = applicationService.addFeedback(id, request.getRecruiterFeedback(), user.getId());
            
            // Backend proxies data to the fastAPI Python Container
            SentimentResult sentiment = sentimentService.analyzeFeedback(request.getRecruiterFeedback());
            
            return ResponseEntity.ok(Map.of(
                "application", app,
                "sentimentAnalysis", sentiment
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
```

### 2. Spring Data JPA Repositories
Repositories eliminate writing raw SQL queries. They provide CRUD interfaces.

```java
package com.jobtracker.repository;

import com.jobtracker.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserId(Long userId);
    List<Application> findByUserIdAndStatus(Long userId, String status);
    Optional<Application> findByIdAndUserId(Long id, Long userId);
}
```

### 3. Entity Definitions
Java entities define actual tables directly in code. `application_date` translates cleanly into structural metadata properties.

```java
@Entity
@Table(name = "applications")
@Data
public class Application {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;
    
    private String status;
}
```
