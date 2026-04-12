package com.jobtracker.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class InsightSummaryResponse {
    private int totalFeedbackAnalyzed;
    private List<AreaStat> topWeaknesses;
    private List<AreaStat> topStrengths;
    private List<SentimentTrend> sentimentTrend;
    private Map<String, String> improvementProgress;
    private List<String> aiRecommendations;

    @Data
    @Builder
    public static class AreaStat {
        private String area;
        private int count;
        private int percentage;
    }

    @Data
    @Builder
    public static class SentimentTrend {
        private String week;
        private double avgPolarity;
    }
}
