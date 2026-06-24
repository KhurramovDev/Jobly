package com.jobportal.api.controller;

import com.jobportal.api.dto.ResumeRequest;
import com.jobportal.api.entity.Resume;
import com.jobportal.api.security.UserDetailsImpl;
import com.jobportal.api.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping
    @PreAuthorize("hasRole('SEEKER')")
    public ResponseEntity<Resume> saveResume(@RequestBody ResumeRequest request,
                                             @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(resumeService.saveOrUpdate(request, userDetails.getId()));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('SEEKER')")
    public ResponseEntity<Resume> getMyResume(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(resumeService.getByUserId(userDetails.getId()));
    }
}
