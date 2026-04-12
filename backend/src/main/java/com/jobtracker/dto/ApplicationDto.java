package com.jobtracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ApplicationDto {
    private Long id;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job role is required")
    private String jobRole;

    private String location;
    private String platform;

    @NotNull(message = "Application date is required")
    private LocalDate applicationDate;

    private String status;
    private LocalDate followUpDate;
    private String recruiterFeedback;
    private String sentimentResult;
    private String notes;
}
