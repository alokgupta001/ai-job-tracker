package com.jobtracker.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "feedback_insights")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Column(name = "analyzed_at", updatable = false)
    private LocalDateTime analyzedAt;

    private Float polarity;

    private Float subjectivity;

    @Column(name = "sentiment_label", length = 20)
    private String sentimentLabel;

    @Column(name = "extracted_weaknesses", columnDefinition = "JSON")
    private String extractedWeaknesses;

    @Column(name = "extracted_strengths", columnDefinition = "JSON")
    private String extractedStrengths;

    @Column(name = "improvement_areas", columnDefinition = "JSON")
    private String improvementAreas;

    @PrePersist
    protected void onCreate() {
        analyzedAt = LocalDateTime.now();
    }
}
