package com.jobportal.api.service;

import com.jobportal.api.dto.JobRequest;
import com.jobportal.api.dto.JobResponse;
import com.jobportal.api.entity.Company;
import com.jobportal.api.entity.Job;
import com.jobportal.api.entity.JobType;
import com.jobportal.api.exception.ResourceNotFoundException;
import com.jobportal.api.repository.CompanyRepository;
import com.jobportal.api.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    public JobResponse createJob(JobRequest request, Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found. Please create one first."));
        JobType jobType = null;
        if (request.getJobType() != null && !request.getJobType().isBlank()) {
            jobType = JobType.valueOf(request.getJobType().toUpperCase());
        }
        Job job = Job.builder()
                .company(company)
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .location(request.getLocation())
                .jobType(jobType)
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .active(true)
                .build();
        return JobResponse.fromEntity(jobRepository.save(job));
    }

    public Page<JobResponse> searchJobs(String keyword, String location, String jobType, Pageable pageable) {
        String type = null;
        if (jobType != null && !jobType.isBlank()) {
            try { JobType.valueOf(jobType.toUpperCase()); type = jobType.toUpperCase(); } catch (Exception ignored) {}
        }
        return jobRepository.searchJobs(keyword, location, type, pageable)
                .map(JobResponse::fromEntity);
    }

    public JobResponse getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + id));
        return JobResponse.fromEntity(job);
    }

    public List<JobResponse> getJobsByEmployer(Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        return jobRepository.findByCompanyId(company.getId()).stream()
                .map(JobResponse::fromEntity).collect(Collectors.toList());
    }

    public JobResponse updateJob(Long jobId, JobRequest request, Long userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        if (!job.getCompany().getUser().getId().equals(userId)) {
            throw new IllegalStateException("You are not authorized to update this job");
        }
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setLocation(request.getLocation());
        if (request.getJobType() != null) {
            job.setJobType(JobType.valueOf(request.getJobType().toUpperCase()));
        }
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        return JobResponse.fromEntity(jobRepository.save(job));
    }

    public void deleteJob(Long jobId, Long userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found: " + jobId));
        // Admins can also delete any job - check handled in controller
        jobRepository.delete(job);
    }

    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(JobResponse::fromEntity).collect(Collectors.toList());
    }

    public long countActiveJobs() {
        return jobRepository.countByActiveTrue();
    }

    public long countAllJobs() {
        return jobRepository.count();
    }
}
