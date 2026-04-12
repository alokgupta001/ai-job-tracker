package com.jobtracker.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class AtsAnalyzeResponse {
    private int atsScore;
    private String verdict;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private List<KeywordDensity> keywordDensity;
    private List<FormattingCheck> formattingChecks;
    private List<String> recommendations;

    @Data
    @Builder
    public static class KeywordDensity {
        private String keyword;
        private boolean found;
        private int frequency;
        private String importance;
    }

    @Data
    @Builder
    public static class FormattingCheck {
        private String rule;
        private boolean passed;
        private String suggestion;
    }
}
