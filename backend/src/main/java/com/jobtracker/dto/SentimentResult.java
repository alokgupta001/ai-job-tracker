package com.jobtracker.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class SentimentResult {
    private double polarity;
    private double subjectivity;
    private String sentimentLabel;
    private List<String> extractedWeaknesses;
    private List<String> extractedStrengths;
    private List<Map<String, Object>> improvementAreas;
    private List<String> keywords;
}
