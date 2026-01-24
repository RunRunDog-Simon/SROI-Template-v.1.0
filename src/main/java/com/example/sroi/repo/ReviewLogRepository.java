package com.example.sroi.repo;

import com.example.sroi.domain.ReviewLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewLogRepository extends JpaRepository<ReviewLog, Long> {
    List<ReviewLog> findByProjectIdOrderByCreatedAtAsc(Long projectId);
}
