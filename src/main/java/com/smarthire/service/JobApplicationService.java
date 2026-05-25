package com.smarthire.service;

import com.smarthire.dto.request.JobApplicationRequest;
import com.smarthire.dto.request.StageUpdateRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.entity.*;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final StageHistoryRepository stageHistoryRepository;

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public ApiResponse.ApplicationResponse create(JobApplicationRequest req) {
        User user = getCurrentUser();

        JobApplication app = JobApplication.builder()
                .user(user)
                .companyName(req.getCompanyName())
                .jobTitle(req.getJobTitle())
                .jobUrl(req.getJobUrl())
                .location(req.getLocation())
                .stage(req.getStage())
                .priority(req.getPriority())
                .appliedDate(req.getAppliedDate())
                .followUpDate(req.getFollowUpDate())
                .notes(req.getNotes())
                .salaryRange(req.getSalaryRange())
                .contactName(req.getContactName())
                .contactEmail(req.getContactEmail())
                .build();

        JobApplication saved = applicationRepository.save(app);

        // Record initial stage in history
        stageHistoryRepository.save(StageHistory.builder()
                .application(saved)
                .fromStage(null)
                .toStage(saved.getStage())
                .note(req.getStageNote() != null ? req.getStageNote() : "Application created")
                .build());

        return mapToResponse(saved);
    }

    public Page<ApiResponse.ApplicationResponse> getAll(
            JobApplication.Stage stage,
            JobApplication.Priority priority,
            String search,
            Pageable pageable) {
        User user = getCurrentUser();
        return applicationRepository.findWithFilters(user.getId(), stage, priority, search, pageable)
                .map(this::mapToResponse);
    }

    public ApiResponse.ApplicationResponse getById(Long id) {
        User user = getCurrentUser();
        JobApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUser().getId().equals(user.getId()))
            throw new BadRequestException("Access denied");
        return mapToResponse(app);
    }

    @Transactional
    public ApiResponse.ApplicationResponse update(Long id, JobApplicationRequest req) {
        User user = getCurrentUser();
        JobApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUser().getId().equals(user.getId()))
            throw new BadRequestException("Access denied");

        JobApplication.Stage oldStage = app.getStage();

        app.setCompanyName(req.getCompanyName());
        app.setJobTitle(req.getJobTitle());
        app.setJobUrl(req.getJobUrl());
        app.setLocation(req.getLocation());
        app.setStage(req.getStage());
        app.setPriority(req.getPriority());
        app.setAppliedDate(req.getAppliedDate());
        app.setFollowUpDate(req.getFollowUpDate());
        app.setNotes(req.getNotes());
        app.setSalaryRange(req.getSalaryRange());
        app.setContactName(req.getContactName());
        app.setContactEmail(req.getContactEmail());

        if (!oldStage.equals(req.getStage())) {
            stageHistoryRepository.save(StageHistory.builder()
                    .application(app)
                    .fromStage(oldStage)
                    .toStage(req.getStage())
                    .note(req.getStageNote())
                    .build());
        }

        return mapToResponse(applicationRepository.save(app));
    }

    @Transactional
    public ApiResponse.ApplicationResponse updateStage(Long id, StageUpdateRequest req) {
        User user = getCurrentUser();
        JobApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUser().getId().equals(user.getId()))
            throw new BadRequestException("Access denied");

        JobApplication.Stage oldStage = app.getStage();
        app.setStage(req.getStage());
        applicationRepository.save(app);

        stageHistoryRepository.save(StageHistory.builder()
                .application(app)
                .fromStage(oldStage)
                .toStage(req.getStage())
                .note(req.getNote())
                .build());

        return mapToResponse(app);
    }

    @Transactional
    public void delete(Long id) {
        User user = getCurrentUser();
        JobApplication app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        if (!app.getUser().getId().equals(user.getId()))
            throw new BadRequestException("Access denied");
        applicationRepository.delete(app);
    }

    private ApiResponse.ApplicationResponse mapToResponse(JobApplication app) {
        List<ApiResponse.StageHistoryResponse> history = app.getStageHistory() == null ? List.of() :
                app.getStageHistory().stream().map(h -> ApiResponse.StageHistoryResponse.builder()
                        .id(h.getId())
                        .fromStage(h.getFromStage())
                        .toStage(h.getToStage())
                        .note(h.getNote())
                        .changedAt(h.getChangedAt())
                        .build()).collect(Collectors.toList());

        return ApiResponse.ApplicationResponse.builder()
                .id(app.getId())
                .companyName(app.getCompanyName())
                .jobTitle(app.getJobTitle())
                .jobUrl(app.getJobUrl())
                .location(app.getLocation())
                .stage(app.getStage())
                .priority(app.getPriority())
                .appliedDate(app.getAppliedDate())
                .followUpDate(app.getFollowUpDate())
                .notes(app.getNotes())
                .salaryRange(app.getSalaryRange())
                .contactName(app.getContactName())
                .contactEmail(app.getContactEmail())
                .stageHistory(history)
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
}
