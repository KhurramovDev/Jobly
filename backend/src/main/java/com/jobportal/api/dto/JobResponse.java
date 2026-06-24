package com.jobportal.api.dto;

import com.jobportal.api.entity.Job;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String requirements;
    private String location;
    private String jobType;
    private Integer salaryMin;
    private Integer salaryMax;
    private boolean active;
    private LocalDateTime createdAt;
    private Long companyId;
    private String companyName;
    private String companyLogoUrl;

    public static JobResponse fromEntity(Job job) {
        JobResponse r = new JobResponse();
        r.setId(job.getId());
        r.setTitle(job.getTitle());
        r.setDescription(job.getDescription());
        r.setRequirements(job.getRequirements());
        r.setLocation(job.getLocation());
        r.setJobType(job.getJobType() != null ? job.getJobType().name() : null);
        r.setSalaryMin(job.getSalaryMin());
        r.setSalaryMax(job.getSalaryMax());
        r.setActive(job.isActive());
        r.setCreatedAt(job.getCreatedAt());
        r.setCompanyId(job.getCompany().getId());
        r.setCompanyName(job.getCompany().getName());
        r.setCompanyLogoUrl(job.getCompany().getLogoUrl());
        return r;
    }
}
