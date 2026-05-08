package com.jobtracker.controller;

import com.jobtracker.dto.ApplicationDto;
import com.jobtracker.dto.FeedbackRequest;
import com.jobtracker.dto.SentimentResult;
import com.jobtracker.model.Application;
import com.jobtracker.model.User;
import com.jobtracker.service.ApplicationService;
import com.jobtracker.service.SentimentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final SentimentService sentimentService;

    @GetMapping
    public ResponseEntity<List<Application>> getApplications(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {
        return ResponseEntity.ok(applicationService.getApplications(user.getId(), status, search));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getApplication(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        try {
            Application app = applicationService.getApplication(id, user.getId());
            return ResponseEntity.ok(app);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createApplication(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ApplicationDto dto) {
        try {
            Application app = applicationService.createApplication(dto, user);
            return ResponseEntity.ok(app);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateApplication(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody ApplicationDto dto) {
        try {
            Application app = applicationService.updateApplication(id, dto, user.getId());
            return ResponseEntity.ok(app);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteApplication(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        try {
            applicationService.deleteApplication(id, user.getId());
            return ResponseEntity.ok(Map.of("message", "Application deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<?> addFeedback(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @RequestBody FeedbackRequest request) {
        try {
            Application app = applicationService.addFeedback(id, request.getRecruiterFeedback(), user.getId());
            
            // Also return the detailed sentiment analysis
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
