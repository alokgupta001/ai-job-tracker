-- ============================================
-- AI-Powered Job Application Tracker - Schema
-- ============================================

CREATE DATABASE IF NOT EXISTS jobtracker;
USE jobtracker;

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
    location VARCHAR(200),
    platform VARCHAR(100),
    application_date DATE NOT NULL,
    status ENUM('Applied', 'Interview Scheduled', 'Rejected', 'Offer Received') DEFAULT 'Applied',
    follow_up_date DATE,
    recruiter_feedback TEXT,
    sentiment_result VARCHAR(50),
    notes TEXT,
    ai_insights TEXT,
    ats_score INT,
    ats_verdict VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_app_user (user_id),
    INDEX idx_app_status (status),
    INDEX idx_app_company (company_name),
    INDEX idx_app_follow_up (follow_up_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Resumes table
CREATE TABLE resumes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    resume_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    version INT DEFAULT 1,
    overleaf_link VARCHAR(500) DEFAULT NULL,
    upload_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resume_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Weekly Reports table
CREATE TABLE weekly_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    week_start DATE NOT NULL,
    week_end DATE NOT NULL,
    total_applications INT DEFAULT 0,
    interviews_scheduled INT DEFAULT 0,
    rejections INT DEFAULT 0,
    offers_received INT DEFAULT 0,
    interview_conversion_rate DECIMAL(5,2) DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_report_user_week (user_id, week_start)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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
