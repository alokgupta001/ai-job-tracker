package com.jobtracker.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobtracker.dto.InsightSummaryResponse;
import com.jobtracker.model.FeedbackInsight;
import com.jobtracker.repository.FeedbackInsightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class InsightService {

    private final FeedbackInsightRepository insightRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public InsightService(FeedbackInsightRepository insightRepository, ObjectMapper objectMapper) {
        this.insightRepository = insightRepository;
        this.objectMapper = objectMapper;
    }

    public InsightSummaryResponse getInsightSummary(Long userId) {
        List<FeedbackInsight> insights = insightRepository.findAllByUserId(userId);
        
        int total = insights.size();
        if (total == 0) {
            return InsightSummaryResponse.builder()
                .totalFeedbackAnalyzed(0)
                .topWeaknesses(Collections.emptyList())
                .topStrengths(Collections.emptyList())
                .sentimentTrend(Collections.emptyList())
                .improvementProgress(Collections.emptyMap())
                .aiRecommendations(Collections.singletonList("Submit more feedback to get AI recommendations."))
                .build();
        }

        Map<String, Integer> weaknessCounts = new HashMap<>();
        Map<String, Integer> strengthCounts = new HashMap<>();
        
        // Count frequencies of weaknesses and strengths
        for (FeedbackInsight insight : insights) {
            List<String> wList = parseJsonList(insight.getExtractedWeaknesses());
            for (String w : wList) {
                weaknessCounts.put(w, weaknessCounts.getOrDefault(w, 0) + 1);
            }
            
            List<String> sList = parseJsonList(insight.getExtractedStrengths());
            for (String s : sList) {
                strengthCounts.put(s, strengthCounts.getOrDefault(s, 0) + 1);
            }
        }

        List<InsightSummaryResponse.AreaStat> topWeaknesses = convertToAreaStats(weaknessCounts, total);
        List<InsightSummaryResponse.AreaStat> topStrengths = convertToAreaStats(strengthCounts, total);

        // Compute sentiment trend (mocked grouping by week for simplicity using analyzedAt)
        // In real scenario, we'd group by `Week-Year` format.
        List<InsightSummaryResponse.SentimentTrend> trend = new ArrayList<>();
        int weekCounter = 1;
        double currentTotal = 0;
        int currentCount = 0;
        for (FeedbackInsight insight : insights) {
            currentTotal += insight.getPolarity();
            currentCount++;
            if (currentCount % 2 == 0 || insight.equals(insights.get(insights.size() - 1))) {
                trend.add(InsightSummaryResponse.SentimentTrend.builder()
                    .week("Week " + weekCounter++)
                    .avgPolarity(Math.round((currentTotal / currentCount) * 100.0) / 100.0)
                    .build());
                currentTotal = 0;
                currentCount = 0;
            }
        }

        Map<String, String> improvementProgress = new HashMap<>();
        for (InsightSummaryResponse.AreaStat stat : topWeaknesses) {
            improvementProgress.put(stat.getArea(), stat.getPercentage() > 50 ? "declining" : "improving");
        }

        List<String> recommendations = new ArrayList<>();
        if (!topWeaknesses.isEmpty()) {
            recommendations.add("Focus on improving " + topWeaknesses.get(0).getArea());
            if (topWeaknesses.get(0).getArea().equalsIgnoreCase("DSA")) {
                recommendations.add("Solve 3 LeetCode medium problems daily.");
            }
        }
        if (trend.size() > 1 && trend.get(trend.size() - 1).getAvgPolarity() > trend.get(trend.size() - 2).getAvgPolarity()) {
            recommendations.add("You are improving in recent interviews!");
        }

        return InsightSummaryResponse.builder()
            .totalFeedbackAnalyzed(total)
            .topWeaknesses(topWeaknesses)
            .topStrengths(topStrengths)
            .sentimentTrend(trend)
            .improvementProgress(improvementProgress)
            .aiRecommendations(recommendations)
            .build();
    }

    private List<InsightSummaryResponse.AreaStat> convertToAreaStats(Map<String, Integer> counts, int total) {
        return counts.entrySet().stream()
            .map(e -> InsightSummaryResponse.AreaStat.builder()
                .area(e.getKey())
                .count(e.getValue())
                .percentage((int) Math.round(((double) e.getValue() / total) * 100.0))
                .build())
            .sorted((a, b) -> Integer.compare(b.getCount(), a.getCount()))
            .collect(Collectors.toList());
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.trim().isEmpty() || json.equals("null")) return Collections.emptyList();
        try {
            List<String> result = objectMapper.readValue(json, new TypeReference<List<String>>() {});
            return result != null ? result : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
