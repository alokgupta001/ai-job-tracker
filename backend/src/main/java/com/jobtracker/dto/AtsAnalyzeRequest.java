package com.jobtracker.dto;

import lombok.Data;
import java.util.List;

@Data
public class AtsAnalyzeRequest {
    private String jobTitle;
    private String jobDescription;
    private String resumeText;
}
