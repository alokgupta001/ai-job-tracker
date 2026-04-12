package com.jobtracker.controller;

import com.jobtracker.dto.InsightSummaryResponse;
import com.jobtracker.model.User;
import com.jobtracker.service.InsightService;
import com.jobtracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/insights")
@CrossOrigin(origins = "*")
public class InsightController {

    private final InsightService insightService;
    private final UserService userService;

    @Autowired
    public InsightController(InsightService insightService, UserService userService) {
        this.insightService = insightService;
        this.userService = userService;
    }

    @GetMapping("/summary")
    public ResponseEntity<InsightSummaryResponse> getSummary(@org.springframework.security.core.annotation.AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(insightService.getInsightSummary(user.getId()));
    }
}
