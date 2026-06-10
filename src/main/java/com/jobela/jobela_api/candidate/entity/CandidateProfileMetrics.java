package com.jobela.jobela_api.candidate.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidate_profile_metrics")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CandidateProfileMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id",  nullable = false, unique = true)
    private Candidate candidate;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "profile_completeness")
    private Integer profileCompleteness;

    @Column(name = "last_profile_update_at")
    private LocalDateTime lastProfileUpdateAt;

    @Column(name = "createdAt", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updatedAt", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        var now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
