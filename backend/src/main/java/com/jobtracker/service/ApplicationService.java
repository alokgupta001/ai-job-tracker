package com.jobtracker.service;

import com.jobtracker.dto.ApplicationDto;
import com.jobtracker.model.Application;
import com.jobtracker.model.User;
import com.jobtracker.repository.ApplicationRepository;
import com.jobtracker.repository.FeedbackInsightRepository;
import com.jobtracker.model.FeedbackInsight;
import com.jobtracker.dto.SentimentResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final SentimentService sentimentService;
    private final FeedbackInsightRepository feedbackInsightRepository;
    private final ObjectMapper objectMapper;

    public List<Application> getApplications(Long userId, String status, String search) {
        if (status != null && search != null) {
            return applicationRepository.searchByCompanyAndStatus(userId, search, status);
        } else if (status != null) {
            return applicationRepository.findByUserIdAndStatus(userId, status);
        } else if (search != null) {
            return applicationRepository.searchByCompany(userId, search);
        }
        return applicationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Application createApplication(ApplicationDto dto, User user) {
        Application app = Application.builder()
                .user(user)
                .companyName(dto.getCompanyName())
                .jobRole(dto.getJobRole())
                .location(dto.getLocation())
                .platform(dto.getPlatform())
                .applicationDate(dto.getApplicationDate())
                .status(dto.getStatus() != null ? dto.getStatus() : "Applied")
                .followUpDate(dto.getFollowUpDate())
                .recruiterFeedback(dto.getRecruiterFeedback())
                .notes(dto.getNotes())
                .build();

        app = applicationRepository.save(app);

        // If feedback is provided, analyze sentiment
        if (dto.getRecruiterFeedback() != null && !dto.getRecruiterFeedback().isBlank()) {
            var result = sentimentService.analyzeFeedback(dto.getRecruiterFeedback());
            app.setSentimentResult(result.getSentimentLabel());
            app = applicationRepository.save(app);
            saveFeedbackInsight(app, result);
        }

        return app;
    }

    public Application updateApplication(Long id, ApplicationDto dto, Long userId) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!app.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        app.setCompanyName(dto.getCompanyName());
        app.setJobRole(dto.getJobRole());
        app.setLocation(dto.getLocation());
        app.setPlatform(dto.getPlatform());
        app.setApplicationDate(dto.getApplicationDate());
        app.setStatus(dto.getStatus());
        app.setFollowUpDate(dto.getFollowUpDate());
        app.setNotes(dto.getNotes());

        // Re-analyze sentiment if feedback changed
        if (dto.getRecruiterFeedback() != null && !dto.getRecruiterFeedback().isBlank()) {
            if (!dto.getRecruiterFeedback().equals(app.getRecruiterFeedback())) {
                var result = sentimentService.analyzeFeedback(dto.getRecruiterFeedback());
                app.setSentimentResult(result.getSentimentLabel());
                app.setRecruiterFeedback(dto.getRecruiterFeedback());
                app = applicationRepository.save(app);
                saveFeedbackInsight(app, result);
                return app;
            }
            app.setRecruiterFeedback(dto.getRecruiterFeedback());
        }

        return applicationRepository.save(app);
    }

    @Transactional
    public void deleteApplication(Long id, Long userId) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!app.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        // Delete child feedback insights first (FK constraint)
        feedbackInsightRepository.deleteByApplicationId(id);
        applicationRepository.delete(app);
    }

    public Application addFeedback(Long id, String feedback, Long userId) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        if (!app.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized");
        }

        app.setRecruiterFeedback(feedback);

        // Analyze sentiment
        var result = sentimentService.analyzeFeedback(feedback);
        app.setSentimentResult(result.getSentimentLabel());

        app = applicationRepository.save(app);
        saveFeedbackInsight(app, result);
        return app;
    }

    private void saveFeedbackInsight(Application app, SentimentResult result) {
        try {
            FeedbackInsight insight = FeedbackInsight.builder()
                .application(app)
                .polarity((float) result.getPolarity())
                .subjectivity((float) result.getSubjectivity())
                .sentimentLabel(result.getSentimentLabel())
                .extractedWeaknesses(objectMapper.writeValueAsString(result.getExtractedWeaknesses()))
                .extractedStrengths(objectMapper.writeValueAsString(result.getExtractedStrengths()))
                .improvementAreas(objectMapper.writeValueAsString(result.getImprovementAreas()))
                .build();
            feedbackInsightRepository.save(insight);
        } catch (Exception e) {
            // Log error
        }
    }
}
