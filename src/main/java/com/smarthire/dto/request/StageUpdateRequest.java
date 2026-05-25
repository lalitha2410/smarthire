package com.smarthire.dto.request;

import com.smarthire.entity.JobApplication;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StageUpdateRequest {
    @NotNull(message = "Stage is required")
    private JobApplication.Stage stage;
    private String note;
}
