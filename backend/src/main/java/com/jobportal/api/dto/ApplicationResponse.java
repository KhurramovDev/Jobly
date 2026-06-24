package com.jobportal.api.dto;

import com.jobportal.api.entity.JobApplication;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ApplicationResponse {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private Long resumeId;
    private String candidateName;
    private String candidateEmail;
    private String status;
    private LocalDateTime appliedAt;

    public static ApplicationResponse fromEntity(JobApplication app) {
        ApplicationResponse r = new ApplicationResponse();
        r.setId(app.getId());
        r.setJobId(app.getJob().getId());
        r.setJobTitle(app.getJob().getTitle());
        r.setCompanyName(app.getJob().getCompany().getName());
        r.setResumeId(app.getResume().getId());
        r.setCandidateName(app.getResume().getFirstName() + " " + app.getResume().getLastName());
        r.setCandidateEmail(app.getResume().getUser().getEmail());
        r.setStatus(app.getStatus().name());
        r.setAppliedAt(app.getAppliedAt());
        return r;
    }
}
