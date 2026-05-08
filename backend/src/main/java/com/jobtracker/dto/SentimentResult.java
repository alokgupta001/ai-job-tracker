package com.jobtracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SentimentResult {
    private double polarity;
    private double subjectivity;

    @JsonProperty("sentiment_label")
    private String sentimentLabel;

    @JsonProperty("extracted_weaknesses")
    private List<String> extractedWeaknesses;

    @JsonProperty("extracted_strengths")
    private List<String> extractedStrengths;

    @JsonProperty("improvement_areas")
    private List<Map<String, Object>> improvementAreas;

    private List<String> keywords;
}
