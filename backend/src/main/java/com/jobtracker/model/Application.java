package com.jobtracker.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "company_name", nullable = false, length = 200)
    private String companyName;

    @Column(name = "job_role", nullable = false, length = 200)
    private String jobRole;

    @Column(length = 200)
    private String location;

    @Column(length = 100)
    private String platform;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    @Column(length = 30)
    private String status;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @Column(name = "recruiter_feedback", columnDefinition = "TEXT")
    private String recruiterFeedback;

    @Column(name = "sentiment_result", length = 50)
    private String sentimentResult;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "ai_insights", columnDefinition = "TEXT")
    private String aiInsights;

    @Column(name = "ats_score")
    private Integer atsScore;

    @Column(name = "ats_verdict", length = 20)
    private String atsVerdict;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) status = "Applied";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
