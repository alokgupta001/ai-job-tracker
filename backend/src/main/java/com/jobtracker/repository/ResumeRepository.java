package com.jobtracker.repository;

import com.jobtracker.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByUserIdOrderByUploadDateDesc(Long userId);

    @Query("SELECT COALESCE(MAX(r.version), 0) FROM Resume r WHERE r.user.id = :userId AND r.resumeName = :name")
    int findMaxVersion(@Param("userId") Long userId, @Param("name") String name);
}
