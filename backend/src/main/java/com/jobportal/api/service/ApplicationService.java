package com.jobportal.api.service;

import com.jobportal.api.dto.ApplicationResponse;
import com.jobportal.api.entity.*;
import com.jobportal.api.exception.ResourceNotFoundException;
import com.jobportal.api.repository.ApplicationRepository;
import com.jobportal.api.repository.JobRepository;
import com.jobportal.api.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final ResumeRepository resumeRepository;

    public ApplicationResponse apply(Long jobId, Long userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        if (!job.isActive()) {
            throw new IllegalStateException("This job is no longer active");
        }
        if (applicationRepository.existsByJobIdAndResumeUserId(jobId, userId)) {
            throw new IllegalStateException("You have already applied for this job");
        }
        Resume resume = resumeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Please create your resume before applying"));
        JobApplication application = JobApplication.builder()
                .job(job)
                .resume(resume)
                .status(ApplicationStatus.PENDING)
                .build();
        return ApplicationResponse.fromEntity(applicationRepository.save(application));
    }

    public List<ApplicationResponse> getApplicationsForJob(Long jobId) {
        return applicationRepository.findByJobId(jobId).stream()
                .map(ApplicationResponse::fromEntity).collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsForSeeker(Long userId) {
        return applicationRepository.findByResumeUserId(userId).stream()
                .map(ApplicationResponse::fromEntity).collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsForEmployer(Long userId) {
        return applicationRepository.findByEmployerId(userId).stream()
                .map(ApplicationResponse::fromEntity).collect(Collectors.toList());
    }

    public ApplicationResponse updateStatus(Long applicationId, String status, Long userId) {
        JobApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));
        app.setStatus(ApplicationStatus.valueOf(status.toUpperCase()));
        return ApplicationResponse.fromEntity(applicationRepository.save(app));
    }

    public List<ApplicationResponse> getAllApplications() {
        return applicationRepository.findAllOrderedByDate().stream()
                .map(ApplicationResponse::fromEntity).collect(Collectors.toList());
    }

    public long countAll() {
        return applicationRepository.countAll();
    }
}
