package com.jobtracker.service;

import com.jobtracker.dto.SentimentResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.Map;

@Service
@Slf4j
public class SentimentService {

    private final WebClient webClient;

    public SentimentService(@Value("${ai.service.url}") String aiServiceUrl) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(10));

        this.webClient = WebClient.builder()
                .baseUrl(aiServiceUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();

        log.info("AI Sentiment Service configured at: {}", aiServiceUrl);
    }

    public SentimentResult analyzeFeedback(String feedback) {
        try {
            SentimentResult result = webClient.post()
                    .uri("/analyze-feedback")
                    .bodyValue(Map.of("feedback", feedback))
                    .retrieve()
                    .bodyToMono(SentimentResult.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            // Normalize sentiment label from UPPERCASE to Title Case
            // AI service returns "POSITIVE", "NEGATIVE", "MIXED"
            // Frontend expects "Positive", "Negative", "Mixed"
            if (result != null && result.getSentimentLabel() != null) {
                String label = result.getSentimentLabel();
                result.setSentimentLabel(
                    label.substring(0, 1).toUpperCase() + label.substring(1).toLowerCase()
                );
            }

            return result;
        } catch (Exception e) {
            log.error("Failed to call AI sentiment service: {}", e.getMessage());
            // Fallback: return a default result instead of failing
            SentimentResult fallback = new SentimentResult();
            fallback.setSentimentLabel("Unknown");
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
