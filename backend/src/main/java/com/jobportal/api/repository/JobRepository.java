package com.jobportal.api.repository;

import com.jobportal.api.entity.Job;
import com.jobportal.api.entity.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompanyId(Long companyId);

    @Query(value = "SELECT * FROM jobs j WHERE j.is_active = true " +
           "AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', CAST(:keyword AS TEXT), '%')) " +
           "     OR LOWER(j.description) LIKE LOWER(CONCAT('%', CAST(:keyword AS TEXT), '%'))) " +
           "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', CAST(:location AS TEXT), '%'))) " +
           "AND (:jobType IS NULL OR j.job_type = CAST(:jobType AS TEXT)) " +
           "ORDER BY j.created_at DESC",
           countQuery = "SELECT COUNT(*) FROM jobs j WHERE j.is_active = true " +
           "AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', CAST(:keyword AS TEXT), '%')) " +
           "     OR LOWER(j.description) LIKE LOWER(CONCAT('%', CAST(:keyword AS TEXT), '%'))) " +
           "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', CAST(:location AS TEXT), '%'))) " +
           "AND (:jobType IS NULL OR j.job_type = CAST(:jobType AS TEXT))",
           nativeQuery = true)
    Page<Job> searchJobs(@Param("keyword") String keyword,
                         @Param("location") String location,
                         @Param("jobType") String jobType,
                         Pageable pageable);

    long countByActiveTrue();
}
