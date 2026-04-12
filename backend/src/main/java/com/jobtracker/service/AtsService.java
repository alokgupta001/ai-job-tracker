package com.jobtracker.service;

import com.jobtracker.dto.AtsAnalyzeRequest;
import com.jobtracker.dto.AtsAnalyzeResponse;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AtsService {

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are", "aren't", "as", "at", 
        "be", "because", "been", "before", "being", "below", "between", "both", "but", "by", "can't", "cannot", "could", 
        "couldn't", "did", "didn't", "do", "does", "doesn't", "doing", "don't", "down", "during", "each", "few", "for", 
        "from", "further", "had", "hadn't", "has", "hasn't", "have", "haven't", "having", "he", "he'd", "he'll", "he's", 
        "her", "here", "here's", "hers", "herself", "him", "himself", "his", "how", "how's", "i", "i'd", "i'll", "i'm", 
        "i've", "if", "in", "into", "is", "isn't", "it", "it's", "its", "itself", "let's", "me", "more", "most", "mustn't", 
        "my", "myself", "no", "nor", "not", "of", "off", "on", "once", "only", "or", "other", "ought", "our", "ours", 
        "ourselves", "out", "over", "own", "same", "shan't", "she", "she'd", "she'll", "she's", "should", "shouldn't", 
        "so", "some", "such", "than", "that", "that's", "the", "their", "theirs", "them", "themselves", "then", "there", 
        "there's", "these", "they", "they'd", "they'll", "they're", "they've", "this", "those", "through", "to", "too", 
        "under", "until", "up", "very", "was", "wasn't", "we", "we'd", "we'll", "we're", "we've", "were", "weren't", 
        "what", "what's", "when", "when's", "where", "where's", "which", "while", "who", "who's", "whom", "why", "why's", 
        "with", "won't", "would", "wouldn't", "you", "you'd", "you'll", "you're", "you've", "your", "yours", "yourself", 
        "yourselves", "experience", "years", "working", "work", "looking", "team", "strong", "preferred"
    ));

    private static final Set<String> TECH_SKILLS = new HashSet<>(Arrays.asList(
        "java", "python", "spring", "react", "sql", "aws", "docker", "kubernetes", "javascript", "typescript", 
        "node.js", "angular", "vue", "html", "css", "c++", "c#", "ruby", "php", "go", "rust", "mysql", "postgresql", 
        "mongodb", "redis", "elasticsearch", "kafka", "rabbitmq", "git", "ci/cd", "jenkins", "linux", "rest", "graphql", 
        "microservices", "azure", "gcp", "terraform", "ansible", "agile", "scrum"
    ));

    public AtsAnalyzeResponse analyze(AtsAnalyzeRequest request) {
        String jd = request.getJobDescription().toLowerCase();
        String resume = request.getResumeText().toLowerCase();

        // 1. Extract Keywords from JD
        Set<String> jdKeywords = extractKeywords(jd);
        
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        List<AtsAnalyzeResponse.KeywordDensity> densityList = new ArrayList<>();
        
        int matchCount = 0;

        for (String kw : jdKeywords) {
            int freq = countMatches(resume, kw);
            boolean found = freq > 0;
            String importance = TECH_SKILLS.contains(kw) ? "HIGH" : "MEDIUM";
            
            densityList.add(AtsAnalyzeResponse.KeywordDensity.builder()
                .keyword(kw)
                .found(found)
                .frequency(freq)
                .importance(importance)
                .build());
                
            if (found) {
                matched.add(kw);
                matchCount++;
            } else {
                missing.add(kw);
            }
        }

        double keywordScore = jdKeywords.isEmpty() ? 0 : ((double) matchCount / jdKeywords.size()) * 60.0;

        // 2. Formatting Checks
        List<AtsAnalyzeResponse.FormattingCheck> formattingChecks = new ArrayList<>();
        int passedChecks = 0;
        int totalChecks = 6;

        // Email check
        boolean hasEmail = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}").matcher(resume).find();
        formattingChecks.add(AtsAnalyzeResponse.FormattingCheck.builder()
            .rule("Contact info (Email)")
            .passed(hasEmail)
            .suggestion(hasEmail ? "Good job including an email." : "Please include a valid email address.")
            .build());
        if(hasEmail) passedChecks++;

        // Phone check
        boolean hasPhone = Pattern.compile("[\\+\\d][\\d\\s\\-\\(\\)]{9,}").matcher(resume).find();
        formattingChecks.add(AtsAnalyzeResponse.FormattingCheck.builder()
            .rule("Contact info (Phone)")
            .passed(hasPhone)
            .suggestion(hasPhone ? "Good job including a phone number." : "Please include a phone number.")
            .build());
        if(hasPhone) passedChecks++;

        // Standard sections check
        boolean hasSections = Pattern.compile("experience|education|skills|summary", Pattern.CASE_INSENSITIVE).matcher(resume).find();
        formattingChecks.add(AtsAnalyzeResponse.FormattingCheck.builder()
            .rule("Standard Section Headers")
            .passed(hasSections)
            .suggestion(hasSections ? "Headers look standard." : "Use standard headers like 'Experience', 'Education', 'Skills'.")
            .build());
        if(hasSections) passedChecks++;

        // Special chars check
        boolean hasSpecialChars = Pattern.compile("[□■→►●•]").matcher(resume).find();
        formattingChecks.add(AtsAnalyzeResponse.FormattingCheck.builder()
            .rule("Standard Bullet Points")
            .passed(!hasSpecialChars)
            .suggestion(!hasSpecialChars ? "Valid bullets used." : "Avoid non-standard symbols for bullet points like ■ or ►.")
            .build());
        if(!hasSpecialChars) passedChecks++;

        // Tables check
        boolean hasTables = Pattern.compile("\\|{2,}").matcher(resume).find();
        formattingChecks.add(AtsAnalyzeResponse.FormattingCheck.builder()
            .rule("No Tables Detected")
            .passed(!hasTables)
            .suggestion(!hasTables ? "No complex tables found." : "ATS systems struggle reading tables. Use standard formatting.")
            .build());
        if(!hasTables) passedChecks++;

        // Length check
        String[] words = request.getResumeText().split("\\s+");
        boolean correctLength = words.length >= 300 && words.length <= 1000;
        formattingChecks.add(AtsAnalyzeResponse.FormattingCheck.builder()
            .rule("Optimal Length")
            .passed(correctLength)
            .suggestion(correctLength ? "Resume length is optimal." : (words.length < 300 ? "Resume is too short (< 300 words)." : "Resume is too long (> 1000 words)."))
            .build());
        if(correctLength) passedChecks++;

        double formatScore = ((double) passedChecks / totalChecks) * 40.0;
        
        int totalScore = (int) Math.round(keywordScore + formatScore);
        
        String verdict;
        if (totalScore >= 75) verdict = "LIKELY_TO_PASS";
        else if (totalScore < 50) verdict = "LIKELY_TO_FAIL";
        else verdict = "BORDERLINE";

        List<String> recommendations = new ArrayList<>();
        missing.stream().filter(TECH_SKILLS::contains).limit(3).forEach(m -> recommendations.add("Consider adding technical skill: " + m));
        if (!correctLength) recommendations.add("Adjust resume length (target 300-1000 words).");
        if (!hasSections) recommendations.add("Use recognizable section headers (Experience, Education, Skills).");

        return AtsAnalyzeResponse.builder()
            .atsScore(totalScore)
            .verdict(verdict)
            .matchedKeywords(matched)
            .missingKeywords(missing)
            .keywordDensity(densityList)
            .formattingChecks(formattingChecks)
            .recommendations(recommendations)
            .build();
    }

    private Set<String> extractKeywords(String text) {
        // Strip punctuation and split
        String[] words = text.replaceAll("[^a-zA-Z0-9\\s]", " ").split("\\s+");
        Set<String> keywords = new HashSet<>();
        
        for (String w : words) {
            String word = w.trim();
            if (word.length() > 4 && !STOP_WORDS.contains(word)) {
                keywords.add(word);
            } else if (TECH_SKILLS.contains(word)) {
                keywords.add(word); // ensure tech skills even if low length (e.g., aws, sql)
            }
        }
        return keywords;
    }

    private int countMatches(String text, String keyword) {
        // Simple regex to find word boundaries so 'java' doesn't match 'javascript'
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(keyword) + "\\b");
        Matcher matcher = pattern.matcher(text);
        int count = 0;
        while (matcher.find()) count++;
        return count;
    }
}
