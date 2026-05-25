package com.smarthire.service;

import com.smarthire.dto.response.ApiResponse;
import com.smarthire.entity.JobApplication;
import com.smarthire.entity.User;
import com.smarthire.repository.JobApplicationRepository;
import com.smarthire.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public ApiResponse.AnalyticsResponse getAnalytics() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow();
        Long userId = user.getId();

        long total = applicationRepository.countByUserIdAndStage(userId, null) +
                     applicationRepository.findByUserId(userId, PageRequest.of(0, Integer.MAX_VALUE)).getTotalElements();

        // use findByUserId for total
        long totalApps = applicationRepository.findByUserId(userId, PageRequest.of(0, 1)).getTotalElements();
        long offers = applicationRepository.countByUserIdAndStage(userId, JobApplication.Stage.OFFER) +
                      applicationRepository.countByUserIdAndStage(userId, JobApplication.Stage.ACCEPTED);
        long rejected = applicationRepository.countByUserIdAndStage(userId, JobApplication.Stage.REJECTED);
        long active = totalApps - rejected -
                      applicationRepository.countByUserIdAndStage(userId, JobApplication.Stage.WITHDRAWN);

        double responseRate = totalApps > 0 ?
                Math.round(((double)(totalApps - applicationRepository.countByUserIdAndStage(userId, JobApplication.Stage.APPLIED)) / totalApps) * 1000.0) / 10.0 : 0;
        double offerRate = totalApps > 0 ?
                Math.round(((double) offers / totalApps) * 1000.0) / 10.0 : 0;

        // By stage
        Map<String, Long> byStage = new LinkedHashMap<>();
        for (JobApplication.Stage stage : JobApplication.Stage.values()) {
            byStage.put(stage.name(), applicationRepository.countByUserIdAndStage(userId, stage));
        }

        // By priority
        Map<String, Long> byPriority = new LinkedHashMap<>();
        byPriority.put("HIGH", applicationRepository.findWithFilters(userId, null, JobApplication.Priority.HIGH, null, PageRequest.of(0,1)).getTotalElements());
        byPriority.put("MEDIUM", applicationRepository.findWithFilters(userId, null, JobApplication.Priority.MEDIUM, null, PageRequest.of(0,1)).getTotalElements());
        byPriority.put("LOW", applicationRepository.findWithFilters(userId, null, JobApplication.Priority.LOW, null, PageRequest.of(0,1)).getTotalElements());

        return ApiResponse.AnalyticsResponse.builder()
                .totalApplications(totalApps)
                .activeApplications(active)
                .offersReceived(offers)
                .rejected(rejected)
                .responseRate(responseRate)
                .offerRate(offerRate)
                .byStage(byStage)
                .byPriority(byPriority)
                .monthlyActivity(List.of())
                .build();
    }
}
