package com.jobportal.api.controller;

import com.jobportal.api.dto.ApplicationResponse;
import com.jobportal.api.security.UserDetailsImpl;
import com.jobportal.api.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping("/job/{jobId}")
    @PreAuthorize("hasRole('SEEKER')")
    public ResponseEntity<ApplicationResponse> apply(@PathVariable Long jobId,
                                                      @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(jobId, userDetails.getId()));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasRole('SEEKER')")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(applicationService.getApplicationsForSeeker(userDetails.getId()));
    }

    @GetMapping("/job/{jobId}/applicants")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<ApplicationResponse>> getJobApplicants(
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(jobId));
    }

    @GetMapping("/employer")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<List<ApplicationResponse>> getEmployerApplications(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(applicationService.getApplicationsForEmployer(userDetails.getId()));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApplicationResponse> updateStatus(@PathVariable Long id,
                                                             @RequestBody Map<String, String> body,
                                                             @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(applicationService.updateStatus(id, body.get("status"), userDetails.getId()));
    }
}
