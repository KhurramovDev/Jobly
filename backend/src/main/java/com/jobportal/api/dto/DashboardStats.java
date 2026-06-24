package com.jobportal.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardStats {
    private long totalUsers;
    private long totalJobs;
    private long totalApplications;
    private long activeJobs;
}
