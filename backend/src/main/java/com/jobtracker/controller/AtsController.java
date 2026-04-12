package com.jobtracker.controller;

import com.jobtracker.dto.AtsAnalyzeRequest;
import com.jobtracker.dto.AtsAnalyzeResponse;
import com.jobtracker.service.AtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ats")
@CrossOrigin(origins = "*")
public class AtsController {

    private final AtsService atsService;

    @Autowired
    public AtsController(AtsService atsService) {
        this.atsService = atsService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<AtsAnalyzeResponse> analyze(@RequestBody AtsAnalyzeRequest request) {
        return ResponseEntity.ok(atsService.analyze(request));
    }
}
