package com.jobportal.api.controller;

import com.jobportal.api.dto.ApplicationResponse;
import com.jobportal.api.dto.DashboardStats;
import com.jobportal.api.dto.JobResponse;
import com.jobportal.api.service.ApplicationService;
import com.jobportal.api.service.JobService;
import com.jobportal.api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    @GetMapping("/dashboard-stats")
    public ResponseEntity<DashboardStats> getDashboardStats() {
        return ResponseEntity.ok(new DashboardStats(
                userService.countAll(),
                jobService.countAllJobs(),
                applicationService.countAll(),
                jobService.countActiveJobs()
        ));
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id, null);
        return ResponseEntity.ok(Map.of("message", "Job deleted by admin"));
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }
}
