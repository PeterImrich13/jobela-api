package com.jobela.jobela_api.candidate.repository;

import com.jobela.jobela_api.candidate.entity.CandidateProfileMetrics;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CandidateProfileMetricsRepository extends JpaRepository<CandidateProfileMetrics, Long> {
    Optional<CandidateProfileMetrics> findByCandidateId(Long candidateId);
}
