package com.smarthire.repository;

import com.smarthire.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Page<JobApplication> findByUserId(Long userId, Pageable pageable);

    Page<JobApplication> findByUserIdAndStage(Long userId, JobApplication.Stage stage, Pageable pageable);

    @Query("SELECT j FROM JobApplication j WHERE j.user.id = :userId AND " +
           "(:stage IS NULL OR j.stage = :stage) AND " +
           "(:priority IS NULL OR j.priority = :priority) AND " +
           "(:search IS NULL OR LOWER(j.companyName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<JobApplication> findWithFilters(
            @Param("userId") Long userId,
            @Param("stage") JobApplication.Stage stage,
            @Param("priority") JobApplication.Priority priority,
            @Param("search") String search,
            Pageable pageable
    );

    // Analytics queries
    @Query("SELECT j.stage, COUNT(j) FROM JobApplication j WHERE j.user.id = :userId GROUP BY j.stage")
    List<Object[]> countByStageForUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(j) FROM JobApplication j WHERE j.user.id = :userId AND j.stage = :stage")
    long countByUserIdAndStage(@Param("userId") Long userId, @Param("stage") JobApplication.Stage stage);

    @Query("SELECT j.companyName, COUNT(j) FROM JobApplication j WHERE j.user.id = :userId " +
           "GROUP BY j.companyName ORDER BY COUNT(j) DESC")
    List<Object[]> topCompaniesByUser(@Param("userId") Long userId, Pageable pageable);

    List<JobApplication> findByUserIdAndFollowUpDateIsNotNull(Long userId);
}
