package com.jobportal.api.service;

import com.jobportal.api.dto.ResumeRequest;
import com.jobportal.api.entity.Resume;
import com.jobportal.api.entity.User;
import com.jobportal.api.exception.ResourceNotFoundException;
import com.jobportal.api.repository.ResumeRepository;
import com.jobportal.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;

    public Resume saveOrUpdate(ResumeRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Resume resume = resumeRepository.findByUserId(userId).orElse(new Resume());
        resume.setUser(user);
        resume.setFirstName(request.getFirstName());
        resume.setLastName(request.getLastName());
        resume.setPhone(request.getPhone());
        resume.setSkills(request.getSkills());
        resume.setExperienceYears(request.getExperienceYears());
        resume.setCvFileUrl(request.getCvFileUrl());
        resume.setSummary(request.getSummary());
        return resumeRepository.save(resume);
    }

    public Resume getByUserId(Long userId) {
        return resumeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found for user: " + userId));
    }
}
