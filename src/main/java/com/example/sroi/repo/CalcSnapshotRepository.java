package com.example.sroi.repo;

import com.example.sroi.domain.CalcSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CalcSnapshotRepository extends JpaRepository<CalcSnapshot, Long> {
    List<CalcSnapshot> findByOutcomeIdOrderByCreatedAtDesc(Long outcomeId);
}
