package com.example.sroi.repo;

import com.example.sroi.domain.Outcome;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OutcomeRepository extends JpaRepository<Outcome, Long> {
    List<Outcome> findByProjectIdOrderByIdAsc(Long projectId);
    Optional<Outcome> findByIdAndProjectId(Long id, Long projectId);
}
