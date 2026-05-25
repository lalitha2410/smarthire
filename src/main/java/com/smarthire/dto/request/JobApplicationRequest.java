package com.smarthire.dto.request;

import com.smarthire.entity.JobApplication;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class JobApplicationRequest {

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String jobUrl;
    private String location;

    @NotNull(message = "Stage is required")
    private JobApplication.Stage stage;

    private JobApplication.Priority priority;
    private LocalDate appliedDate;
    private LocalDate followUpDate;
    private String notes;
    private String salaryRange;
    private String contactName;
    private String contactEmail;
    private String stageNote;
}
