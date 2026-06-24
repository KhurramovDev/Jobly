package com.jobportal.api.repository;

import com.jobportal.api.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByJobId(Long jobId);

    List<JobApplication> findByResumeUserId(Long userId);

    boolean existsByJobIdAndResumeUserId(Long jobId, Long userId);

    @Query("SELECT COUNT(a) FROM JobApplication a")
    long countAll();

    @Query("SELECT a FROM JobApplication a ORDER BY a.appliedAt DESC")
    List<JobApplication> findAllOrderedByDate();

    @Query("SELECT a FROM JobApplication a WHERE a.job.company.user.id = :employerId")
    List<JobApplication> findByEmployerId(@Param("employerId") Long employerId);
}
