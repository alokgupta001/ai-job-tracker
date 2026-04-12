package com.jobtracker.controller;

import com.jobtracker.dto.DashboardStats;
import com.jobtracker.model.User;
import com.jobtracker.model.WeeklyReport;
import com.jobtracker.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getStats(user.getId()));
    }

    @GetMapping("/status-distribution")
    public ResponseEntity<Map<String, Object>> getStatusDistribution(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getStatusDistribution(user.getId()));
    }

    @GetMapping("/weekly-activity")
    public ResponseEntity<List<Map<String, Object>>> getWeeklyActivity(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getWeeklyActivity(user.getId()));
    }

    @GetMapping("/weekly-report")
    public ResponseEntity<List<WeeklyReport>> getWeeklyReports(@AuthenticationPrincipal User user) {
        // Generate current week's report
        dashboardService.generateWeeklyReport(user.getId());
        return ResponseEntity.ok(dashboardService.getAllReports(user.getId()));
    }
}
