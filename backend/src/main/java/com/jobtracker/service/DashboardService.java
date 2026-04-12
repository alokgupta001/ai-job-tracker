package com.jobtracker.service;

import com.jobtracker.dto.DashboardStats;
import com.jobtracker.model.Application;
import com.jobtracker.model.WeeklyReport;
import com.jobtracker.repository.ApplicationRepository;
import com.jobtracker.repository.WeeklyReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final ApplicationRepository applicationRepository;
    private final WeeklyReportRepository weeklyReportRepository;

    public DashboardStats getStats(Long userId) {
        return DashboardStats.builder()
                .totalApplications(applicationRepository.countByUserId(userId))
                .interviews(applicationRepository.countByUserIdAndStatus(userId, "Interview Scheduled"))
                .rejections(applicationRepository.countByUserIdAndStatus(userId, "Rejected"))
                .offers(applicationRepository.countByUserIdAndStatus(userId, "Offer Received"))
                .applied(applicationRepository.countByUserIdAndStatus(userId, "Applied"))
                .build();
    }

    public Map<String, Object> getStatusDistribution(Long userId) {
        Map<String, Object> distribution = new LinkedHashMap<>();
        distribution.put("Applied", applicationRepository.countByUserIdAndStatus(userId, "Applied"));
        distribution.put("Interview Scheduled", applicationRepository.countByUserIdAndStatus(userId, "Interview Scheduled"));
        distribution.put("Rejected", applicationRepository.countByUserIdAndStatus(userId, "Rejected"));
        distribution.put("Offer Received", applicationRepository.countByUserIdAndStatus(userId, "Offer Received"));
        return distribution;
    }

    public List<Map<String, Object>> getWeeklyActivity(Long userId) {
        LocalDate today = LocalDate.now();
        List<Map<String, Object>> weeks = new java.util.ArrayList<>();

        for (int i = 7; i >= 0; i--) {
            LocalDate weekStart = today.minusWeeks(i).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate weekEnd = weekStart.plusDays(6);

            List<Application> apps = applicationRepository.findByUserIdAndDateRange(userId, weekStart, weekEnd);

            Map<String, Object> week = new LinkedHashMap<>();
            week.put("week", weekStart.toString());
            week.put("applications", apps.size());
            weeks.add(week);
        }

        return weeks;
    }

    public WeeklyReport generateWeeklyReport(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = weekStart.plusDays(6);

        List<Application> apps = applicationRepository.findByUserIdAndDateRange(userId, weekStart, weekEnd);

        int total = apps.size();
        int interviews = (int) apps.stream().filter(a -> "Interview Scheduled".equals(a.getStatus())).count();
        int rejections = (int) apps.stream().filter(a -> "Rejected".equals(a.getStatus())).count();
        int offers = (int) apps.stream().filter(a -> "Offer Received".equals(a.getStatus())).count();

        BigDecimal conversionRate = total > 0
                ? BigDecimal.valueOf(interviews * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Upsert
        WeeklyReport report = weeklyReportRepository.findByUserIdAndWeekStart(userId, weekStart)
                .orElse(new WeeklyReport());

        report.setUser(applicationRepository.findByUserIdOrderByCreatedAtDesc(userId).get(0).getUser());
        report.setWeekStart(weekStart);
        report.setWeekEnd(weekEnd);
        report.setTotalApplications(total);
        report.setInterviewsScheduled(interviews);
        report.setRejections(rejections);
        report.setOffersReceived(offers);
        report.setInterviewConversionRate(conversionRate);

        return weeklyReportRepository.save(report);
    }

    public List<WeeklyReport> getAllReports(Long userId) {
        return weeklyReportRepository.findByUserIdOrderByWeekStartDesc(userId);
    }
}
