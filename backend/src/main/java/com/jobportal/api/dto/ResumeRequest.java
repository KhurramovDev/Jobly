package com.jobportal.api.dto;

import lombok.Data;

@Data
public class ResumeRequest {
    private String firstName;
    private String lastName;
    private String phone;
    private String skills;
    private Integer experienceYears;
    private String cvFileUrl;
    private String summary;
}
