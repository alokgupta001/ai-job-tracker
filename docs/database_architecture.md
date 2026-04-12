# Database Architecture and Structure

## Overview
The project employs a robust relational database mapping to permanently structure, preserve, and interlink User entities, their Application tracks, stored Resumes, and Machine Learning Feedback properties structurally.

## Technologies Used
* **MySQL 8.0:** Used as the central Relational Database Management System (RDBMS). It provides reliability, speed, and standard syntax implementations.
* **Hibernate (Backend):** Manages connection schemas organically ensuring synchronicity.

## Core Conceptual Schema Design
```text
database/
├── schema.sql           # Main SQL DDL creating explicit tables
└── seed.sql             # Dummy data generated for initial deployments
```

### High-Level ERD Mapping (Entity Relationship)
* **Users Table:** The root context table.
* **Applications Table:** `Many-To-One` Relationship with `Users`. One User owns Many Applications.
* **Resumes Table:** `Many-To-One` Relationship with `Users`. Associated metadata mapping to OS volume files via `file_path`.
* **Weekly Reports Table:** Snapshots caching user aggregate progression.
* **Feedback Insights Table:** `One-To-One` or `Many-to-One` mapping exclusively bound to the `Application` index referencing sentiment extractions permanently.

## How It's Connected
1. **Container Initialisation:** On running docker-compose, a database volume container initializes and physically injects `database/schema.sql` into the local container volume instantiating all raw root tables.
2. **Spring Boot Handshake:** Automatically, the Spring Boot Java Backend reads `application.properties` configuring Hibernate to connect to `jdbc:mysql://db:3306/jobtracker`.
3. **Data Hydration Context:** When the backend saves complex model entity states using `.save(Application)`, the SQL transaction performs indexing insertions correctly, ensuring ACID persistence.

## Key Code Snippets

### 1. The Core Users and Applications Table Schema
Primary keys, indexing methodologies, and relational referential integrity (`ON DELETE CASCADE`) are strongly forced.

```sql
-- Users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Applications table
CREATE TABLE applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    company_name VARCHAR(200) NOT NULL,
    job_role VARCHAR(200) NOT NULL,
    status ENUM('Applied', 'Interview Scheduled', 'Rejected', 'Offer Received') DEFAULT 'Applied',
    recruiter_feedback TEXT,
    ats_score INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Crucial mapping preventing orphan row existence
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_app_user (user_id),
    INDEX idx_app_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 2. Feedback Relational Context Table
Data that gets returned from the decoupled AI layer must be stored alongside application relationships dynamically using `JSON` field types for array metrics.

```sql
-- Feedback Insights table
CREATE TABLE feedback_insights (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_id BIGINT NOT NULL,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    polarity FLOAT,
    subjectivity FLOAT,
    sentiment_label VARCHAR(20),
    extracted_weaknesses JSON,
    extracted_strengths JSON,
    improvement_areas JSON,
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```
