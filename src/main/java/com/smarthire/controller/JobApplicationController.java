package com.smarthire.controller;

import com.smarthire.dto.request.JobApplicationRequest;
import com.smarthire.dto.request.StageUpdateRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.entity.JobApplication;
import com.smarthire.service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApiResponse.ApplicationResponse> create(
            @Valid @RequestBody JobApplicationRequest req) {
        return ResponseEntity.ok(applicationService.create(req));
    }

    @GetMapping
    public ResponseEntity<Page<ApiResponse.ApplicationResponse>> getAll(
            @RequestParam(required = false) JobApplication.Stage stage,
            @RequestParam(required = false) JobApplication.Priority priority,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        return ResponseEntity.ok(applicationService.getAll(stage, priority, search, PageRequest.of(page, size, sort)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse.ApplicationResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse.ApplicationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest req) {
        return ResponseEntity.ok(applicationService.update(id, req));
    }

    @PatchMapping("/{id}/stage")
    public ResponseEntity<ApiResponse.ApplicationResponse> updateStage(
            @PathVariable Long id,
            @Valid @RequestBody StageUpdateRequest req) {
        return ResponseEntity.ok(applicationService.updateStage(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse.MessageResponse> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.ok(new ApiResponse.MessageResponse("Application deleted", true));
    }
}
