package com.jobtracker.repository;

import com.jobtracker.model.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Application> findByUserIdAndStatus(Long userId, String status);

    @Query("SELECT a FROM Application a WHERE a.user.id = :userId AND LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Application> searchByCompany(@Param("userId") Long userId, @Param("search") String search);

    @Query("SELECT a FROM Application a WHERE a.user.id = :userId AND a.status = :status AND LOWER(a.companyName) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<Application> searchByCompanyAndStatus(@Param("userId") Long userId, @Param("search") String search, @Param("status") String status);

    long countByUserIdAndStatus(Long userId, String status);

    long countByUserId(Long userId);

    @Query("SELECT a FROM Application a WHERE a.followUpDate = :date AND a.status != 'Rejected' AND a.status != 'Offer Received'")
    List<Application> findByFollowUpDate(@Param("date") LocalDate date);

    @Query("SELECT a FROM Application a WHERE a.status = 'Interview Scheduled' AND a.followUpDate = :date")
    List<Application> findUpcomingInterviews(@Param("date") LocalDate date);

    @Query("SELECT a FROM Application a WHERE a.user.id = :userId AND a.applicationDate BETWEEN :start AND :end")
    List<Application> findByUserIdAndDateRange(@Param("userId") Long userId, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
