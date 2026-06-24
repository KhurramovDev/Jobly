package com.jobportal.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JobRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private String requirements;
    private String location;
    private String jobType; // REMOTE, ONSITE, HYBRID
    private Integer salaryMin;
    private Integer salaryMax;
}
