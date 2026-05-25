package com.smarthire.dto.response;

import com.smarthire.entity.JobApplication;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class ApiResponse {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Auth {
        private String token;
        private String tokenType;
        private String username;
        private String fullName;
        private String role;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ApplicationResponse {
        private Long id;
        private String companyName;
        private String jobTitle;
        private String jobUrl;
        private String location;
        private JobApplication.Stage stage;
        private JobApplication.Priority priority;
        private LocalDate appliedDate;
        private LocalDate followUpDate;
        private String notes;
        private String salaryRange;
        private String contactName;
        private String contactEmail;
        private List<StageHistoryResponse> stageHistory;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class StageHistoryResponse {
        private Long id;
        private JobApplication.Stage fromStage;
        private JobApplication.Stage toStage;
        private String note;
        private LocalDateTime changedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AnalyticsResponse {
        private long totalApplications;
        private long activeApplications;
        private long offersReceived;
        private long rejected;
        private double responseRate;
        private double offerRate;
        private Map<String, Long> byStage;
        private Map<String, Long> byPriority;
        private List<MonthlyCount> monthlyActivity;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MonthlyCount {
        private String month;
        private long count;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class MessageResponse {
        private String message;
        private boolean success;
    }
}
