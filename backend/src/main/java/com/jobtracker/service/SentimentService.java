package com.jobtracker.service;

import com.jobtracker.dto.SentimentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
@Slf4j
public class SentimentService {

    private final WebClient webClient;

    public SentimentService(@Value("${ai.service.url}") String aiServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(aiServiceUrl)
                .build();
    }

    public SentimentResult analyzeFeedback(String feedback) {
        try {
            return webClient.post()
                    .uri("/analyze-feedback")
                    .bodyValue(Map.of("feedback", feedback))
                    .retrieve()
                    .bodyToMono(SentimentResult.class)
                    .block();
        } catch (Exception e) {
            log.error("Failed to call AI sentiment service: {}", e.getMessage());
            // Fallback: return a default result instead of failing
            SentimentResult fallback = new SentimentResult();
            fallback.setSentimentLabel("UNKNOWN");
            fallback.setPolarity(0);
            fallback.setSubjectivity(0);
            fallback.setExtractedWeaknesses(java.util.Collections.emptyList());
            fallback.setExtractedStrengths(java.util.Collections.emptyList());
            fallback.setImprovementAreas(java.util.Collections.emptyList());
            fallback.setKeywords(java.util.Collections.emptyList());
            return fallback;
        }
    }
}
