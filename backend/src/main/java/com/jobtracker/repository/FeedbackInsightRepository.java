package com.jobtracker.repository;

import com.jobtracker.model.FeedbackInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FeedbackInsightRepository extends JpaRepository<FeedbackInsight, Long> {
    
    // Find all insights for a specific user to aggregate
    @Query("SELECT f FROM FeedbackInsight f JOIN f.application a WHERE a.user.id = :userId")
    List<FeedbackInsight> findAllByUserId(@Param("userId") Long userId);

    // Delete all insights for an application (needed before deleting the application)
    void deleteByApplicationId(Long applicationId);
}
